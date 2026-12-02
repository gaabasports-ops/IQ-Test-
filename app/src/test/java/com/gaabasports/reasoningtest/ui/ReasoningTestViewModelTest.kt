package com.gaabasports.reasoningtest.ui

import androidx.lifecycle.SavedStateHandle
import com.gaabasports.reasoningtest.data.Clock
import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.Rating
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Covers the whole app flow through the ViewModel: the level picker, answering, moving back and
 * forth, finishing, and - most importantly - coming back after process death with the same
 * questions, the same answers and the same position.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReasoningTestViewModelTest {

    private val mainDispatcher = UnconfinedTestDispatcher()

    private var now: Long = START_MILLIS

    /** Deterministic clock: tests move it forward explicitly. */
    private val clock = Clock { now }

    @Before
    fun setUp() {
        Dispatchers.setMain(mainDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel(handle: SavedStateHandle = SavedStateHandle(), seed: Long = 1L) =
        ReasoningTestViewModel(savedStateHandle = handle, clock = clock, random = Random(seed))

    /** What the operating system would hand back after killing the process. */
    private fun SavedStateHandle.snapshot(): SavedStateHandle =
        SavedStateHandle(keys().associateWith { key -> get<Any?>(key) })

    private fun ReasoningTestViewModel.inProgress(): ReasoningTestUiState.InProgress {
        val state = uiState.value
        assertIs<ReasoningTestUiState.InProgress>(state)
        return state
    }

    /**
     * Plays a whole test. [pick] receives the index of the correct option for each question and
     * returns the option to select, so callers can play perfectly or deliberately get it wrong.
     */
    private fun playThrough(viewModel: ReasoningTestViewModel, pick: (correctIndex: Int) -> Int = { it }) {
        repeat(20) {
            val correct = viewModel.inProgress().question.correctIndex
            viewModel.selectOption(pick(correct))
            viewModel.next()
        }
    }

    // ---- home ------------------------------------------------------------

    @Test
    fun `the app starts on the home screen with the easy level selected`() {
        assertEquals(ReasoningTestUiState.Home(Level.EASY), viewModel().uiState.value)
    }

    @Test
    fun `selecting a level updates the home screen`() {
        val viewModel = viewModel()
        viewModel.selectLevel(Level.HARD)
        assertEquals(ReasoningTestUiState.Home(Level.HARD), viewModel.uiState.value)
    }

    // ---- test ------------------------------------------------------------

    @Test
    fun `starting a test shows the first of twenty questions`() {
        val viewModel = viewModel()
        viewModel.startTest()

        val state = viewModel.inProgress()
        assertEquals(1, state.questionNumber)
        assertEquals(20, state.totalQuestions)
        assertEquals(Level.EASY, state.level)
        assertNull(state.selectedIndex)
        assertEquals(false, state.canGoBack)
        assertEquals(false, state.isLastQuestion)
        assertEquals(0, state.elapsedSeconds)
    }

    @Test
    fun `the selected level decides the difficulty of the test`() {
        val viewModel = viewModel()
        viewModel.selectLevel(Level.HARD)
        viewModel.startTest()
        assertEquals(Level.HARD, viewModel.inProgress().level)
    }

    @Test
    fun `choosing an option is reflected in the state`() {
        val viewModel = viewModel()
        viewModel.startTest()
        viewModel.selectOption(2)
        assertEquals(2, viewModel.inProgress().selectedIndex)
    }

    @Test
    fun `an answer can be changed before moving on`() {
        val viewModel = viewModel()
        viewModel.startTest()
        viewModel.selectOption(0)
        viewModel.selectOption(3)
        assertEquals(3, viewModel.inProgress().selectedIndex)
    }

    @Test
    fun `next is ignored while the question is unanswered`() {
        val viewModel = viewModel()
        viewModel.startTest()
        val before = viewModel.uiState.value
        viewModel.next()
        assertEquals(before, viewModel.uiState.value)
    }

    @Test
    fun `next moves on and the last question reports itself`() {
        val viewModel = viewModel()
        viewModel.startTest()
        viewModel.selectOption(0)
        viewModel.next()
        assertEquals(2, viewModel.inProgress().questionNumber)
        assertEquals(true, viewModel.inProgress().canGoBack)

        repeat(18) {
            viewModel.selectOption(0)
            viewModel.next()
        }
        val last = viewModel.inProgress()
        assertEquals(20, last.questionNumber)
        assertEquals(true, last.isLastQuestion)
    }

    @Test
    fun `back returns to the previous question and keeps its answer`() {
        val viewModel = viewModel()
        viewModel.startTest()
        viewModel.selectOption(1)
        viewModel.next()
        viewModel.selectOption(2)
        viewModel.back()

        val state = viewModel.inProgress()
        assertEquals(1, state.questionNumber)
        assertEquals(1, state.selectedIndex)
    }

    @Test
    fun `back is ignored on the first question`() {
        val viewModel = viewModel()
        viewModel.startTest()
        val before = viewModel.uiState.value
        viewModel.back()
        assertEquals(before, viewModel.uiState.value)
    }

    /**
     * The elapsed time in the UI state is a snapshot: it is recomputed when the timer ticks, not
     * read on demand, so moving the clock alone changes nothing until the next tick.
     *
     * Advancing the scheduler by more than one tick is harmless here because the fake wall clock
     * only moves once, so every tick that runs reports the same value.
     */
    @Test
    fun `elapsed time is refreshed by the timer tick`() {
        val viewModel = viewModel()
        viewModel.startTest()

        now += 95_000
        assertEquals(0, viewModel.inProgress().elapsedSeconds)

        mainDispatcher.scheduler.advanceTimeBy(1_500)
        assertEquals(95, viewModel.inProgress().elapsedSeconds)
    }

    // ---- results ---------------------------------------------------------

    @Test
    fun `a perfect test scores twenty and rates excellent`() {
        val viewModel = viewModel()
        viewModel.startTest()
        playThrough(viewModel)

        val state = viewModel.uiState.value
        val finished = assertIs<ReasoningTestUiState.Finished>(state)
        assertEquals(20, finished.score)
        assertEquals(20, finished.totalQuestions)
        assertEquals(Rating.EXCELLENT, finished.rating)
        assertTrue(finished.wrongAnswers.isEmpty())
    }

    @Test
    fun `every wrong answer is listed for review`() {
        val viewModel = viewModel()
        viewModel.startTest()
        playThrough(viewModel) { (it + 1) % 4 }

        val finished = assertIs<ReasoningTestUiState.Finished>(viewModel.uiState.value)
        assertEquals(0, finished.score)
        assertEquals(Rating.KEEP_PRACTICING, finished.rating)
        assertEquals(20, finished.wrongAnswers.size)
        assertTrue(finished.wrongAnswers.all { !it.isCorrect })
    }

    @Test
    fun `a partially correct test reports the score in between`() {
        val viewModel = viewModel()
        viewModel.startTest()
        repeat(20) { index ->
            val correct = viewModel.inProgress().question.correctIndex
            viewModel.selectOption(if (index < 16) correct else (correct + 1) % 4)
            viewModel.next()
        }

        val finished = assertIs<ReasoningTestUiState.Finished>(viewModel.uiState.value)
        assertEquals(16, finished.score)
        assertEquals(Rating.ABOVE_AVERAGE, finished.rating)
        assertEquals(4, finished.wrongAnswers.size)
    }

    @Test
    fun `new test goes back to the home screen at the same level`() {
        val viewModel = viewModel()
        viewModel.selectLevel(Level.MEDIUM)
        viewModel.startTest()
        playThrough(viewModel)
        viewModel.newTest()

        assertEquals(ReasoningTestUiState.Home(Level.MEDIUM), viewModel.uiState.value)
    }

    @Test
    fun `change level goes back to the home screen`() {
        val viewModel = viewModel()
        viewModel.startTest()
        playThrough(viewModel)
        viewModel.changeLevel()

        assertEquals(ReasoningTestUiState.Home(Level.EASY), viewModel.uiState.value)
    }

    // ---- process death ---------------------------------------------------

    @Test
    fun `an interrupted test is restored exactly as it was`() {
        val handle = SavedStateHandle()
        val first = viewModel(handle)
        first.selectLevel(Level.HARD)
        first.startTest()
        first.selectOption(0)
        first.next()
        first.selectOption(3)

        // The process dies here: only what SavedStateHandle held survives.
        val second = viewModel(handle.snapshot())

        assertEquals(first.uiState.value, second.uiState.value)
        val restored = second.inProgress()
        assertEquals(2, restored.questionNumber)
        assertEquals(3, restored.selectedIndex)
        assertTrue(restored.canGoBack)
    }

    @Test
    fun `a restored test shows the very same question and options`() {
        val handle = SavedStateHandle()
        val first = viewModel(handle, seed = 77L)
        first.startTest()
        first.selectOption(1)
        first.next()

        val second = viewModel(handle.snapshot(), seed = 99L)
        val before = first.inProgress().question
        val after = second.inProgress().question

        assertEquals(before.fingerprint(), after.fingerprint())
        assertEquals(
            before.options.map { it.fingerprint() },
            after.options.map { it.fingerprint() },
        )
    }

    @Test
    fun `a finished test is restored on the results screen`() {
        val handle = SavedStateHandle()
        val first = viewModel(handle)
        first.startTest()
        playThrough(first)

        val second = viewModel(handle.snapshot())
        assertEquals(first.uiState.value, second.uiState.value)
        assertIs<ReasoningTestUiState.Finished>(second.uiState.value)
    }

    @Test
    fun `a corrupted saved session falls back to a fresh start`() {
        val handle = SavedStateHandle(mapOf("test_session" to "not a session at all"))
        assertEquals(ReasoningTestUiState.Home(Level.EASY), viewModel(handle).uiState.value)
    }

    @Test
    fun `a new test after finishing is a different test`() {
        val viewModel = viewModel()
        viewModel.startTest()
        val firstQuestion = viewModel.inProgress().question
        playThrough(viewModel)
        viewModel.newTest()
        viewModel.startTest()

        val secondQuestion = viewModel.inProgress().question
        assertTrue(
            firstQuestion.fingerprint() != secondQuestion.fingerprint() ||
                firstQuestion.options.map { it.fingerprint() } != secondQuestion.options.map { it.fingerprint() },
            "Starting a new test should produce a new question set",
        )
    }

    private companion object {
        const val START_MILLIS = 1_700_000_000_000L
    }
}
