package com.gaabasports.reasoningtest.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gaabasports.reasoningtest.data.Clock
import com.gaabasports.reasoningtest.data.TestSession
import com.gaabasports.reasoningtest.data.TestSessionCodec
import com.gaabasports.reasoningtest.domain.Level
import com.gaabasports.reasoningtest.domain.QuestionGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Owns the whole app: which level is selected, the session in progress and the results.
 *
 * Every mutation rewrites the session into [SavedStateHandle], so the test survives rotation and
 * process death. Questions are regenerated from the stored seed on the way back, which keeps the
 * saved payload tiny; see [TestSessionCodec].
 *
 * @param savedStateHandle where the session is persisted.
 * @param clock wall clock used for the timer and the stored timestamps; injectable for tests.
 * @param random source of the seed for a new test; inject a seeded [Random] for reproducible tests.
 */
class ReasoningTestViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val clock: Clock = Clock.SYSTEM,
    private val random: Random = Random.Default,
) : ViewModel() {

    private var selectedLevel: Level = Level.EASY
    private var session: TestSession? = null
    private var timerJob: Job? = null

    private val _uiState = MutableStateFlow<ReasoningTestUiState>(ReasoningTestUiState.Home(selectedLevel))

    /** The one and only stream the UI observes. */
    val uiState: StateFlow<ReasoningTestUiState> = _uiState.asStateFlow()

    init {
        restoreSession()
        publish()
    }

    // ---- intents ---------------------------------------------------------

    /** Selects the level the next test will use. */
    fun selectLevel(level: Level) {
        selectedLevel = level
        publish()
    }

    /** Starts a brand-new test at the selected level. */
    fun startTest() {
        val seed = random.nextLong()
        session = TestSession.start(selectedLevel, seed, clock.nowMillis(), generatorForSeed(seed))
        persist()
        publish()
        startTimer()
    }

    /** Records (or changes) the answer of the current question. */
    fun selectOption(optionIndex: Int) {
        val current = session ?: return
        if (current.isFinished) return
        session = current.answer(optionIndex)
        persist()
        publish()
    }

    /**
     * Moves to the next question, or finishes the test on the last one.
     *
     * Does nothing while the current question is unanswered, so the UI can never skip ahead even
     * if a button were somehow triggered while disabled.
     */
    fun next() {
        val current = session ?: return
        if (current.isFinished || current.selectedOption == null) return
        val updated = current.next(clock.nowMillis())
        session = updated
        persist()
        if (updated.isFinished) stopTimer() else startTimer()
        publish()
    }

    /** Returns to the previous question so an earlier answer can be changed. */
    fun back() {
        val current = session ?: return
        if (current.isFinished || current.isFirstQuestion) return
        session = current.back()
        persist()
        publish()
    }

    /** Ends the test early; unanswered questions score nothing. */
    fun finish() {
        val current = session ?: return
        if (current.isFinished) return
        session = current.finish(clock.nowMillis())
        persist()
        stopTimer()
        publish()
    }

    /** Discards the results and starts a new test at the same level. */
    fun newTest() {
        stopTimer()
        selectedLevel = session?.level ?: selectedLevel
        session = null
        savedStateHandle.remove<String>(SESSION_KEY)
        publish()
    }

    /** Discards the results and goes back to the level picker. */
    fun changeLevel() {
        stopTimer()
        session = null
        savedStateHandle.remove<String>(SESSION_KEY)
        publish()
    }

    // ---- internals -------------------------------------------------------

    private fun restoreSession() {
        val restored = TestSessionCodec.decode(savedStateHandle.get<String>(SESSION_KEY)) {
            generatorForSeed(it)
        } ?: return
        session = restored
        selectedLevel = restored.level
        if (!restored.isFinished) startTimer()
    }

    private fun persist() {
        val current = session ?: return
        savedStateHandle[SESSION_KEY] = TestSessionCodec.encode(current)
    }

    private fun publish() {
        val current = session
        _uiState.value = when {
            current == null -> ReasoningTestUiState.Home(selectedLevel)

            current.isFinished -> ReasoningTestUiState.Finished(
                level = current.level,
                score = current.score,
                totalQuestions = current.questions.size,
                rating = current.rating,
                elapsedSeconds = current.elapsedMillis(clock.nowMillis()) / MILLIS_PER_SECOND,
                wrongAnswers = current.review.filterNot { it.isCorrect },
            )

            else -> ReasoningTestUiState.InProgress(
                level = current.level,
                questionNumber = current.currentIndex + 1,
                totalQuestions = current.questions.size,
                question = current.currentQuestion,
                selectedIndex = current.selectedOption,
                elapsedSeconds = current.elapsedMillis(clock.nowMillis()) / MILLIS_PER_SECOND,
                canGoBack = !current.isFirstQuestion,
                isLastQuestion = current.isLastQuestion,
            )
        }
    }

    /** Re-publishes once a second so the elapsed time on the test screen keeps moving. */
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(TICK_MILLIS)
                publish()
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun generatorForSeed(seed: Long): QuestionGenerator = QuestionGenerator(Random(seed))

    private companion object {
        const val SESSION_KEY = "test_session"
        const val TICK_MILLIS = 1_000L
        const val MILLIS_PER_SECOND = 1_000L
    }
}
