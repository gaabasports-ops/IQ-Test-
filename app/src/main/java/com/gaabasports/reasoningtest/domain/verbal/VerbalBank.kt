package com.gaabasports.reasoningtest.domain.verbal

import com.gaabasports.reasoningtest.domain.Message

/**
 * One entry of a verbal question bank.
 *
 * The words themselves are question content and stay in Latin script; everything around them
 * (the question template, the explanation, the category and relationship phrases) is a
 * translatable [Message.Resource].
 */
internal data class VerbalItem(
    val text: Message,
    val options: List<Message>,
    val correct: Message,
    val explanation: Message,
)

/**
 * Curated verbal question banks.
 *
 * Every list is ordered from easier to harder, which is what the generator uses to split a bank
 * into an "easier half" and a "harder half" for [com.gaabasports.reasoningtest.domain.Level.EASY]
 * and [com.gaabasports.reasoningtest.domain.Level.HARD].
 */
internal object VerbalBank {

    val analogies: List<VerbalItem> = listOf(
        analogy("Finger", "Hand", "Leaf", "Branch", listOf("Root", "Tree", "Flower"), "rel_part_of"),
        analogy("Puppy", "Dog", "Kitten", "Cat", listOf("Horse", "Cow", "Sheep"), "rel_young_of"),
        analogy("Doctor", "Hospital", "Teacher", "School", listOf("Shop", "Garden", "Bank"), "rel_place_of_work"),
        analogy("Pen", "Write", "Knife", "Cut", listOf("Eat", "Cook", "Wash"), "rel_used_to"),
        analogy("Cow", "Milk", "Hen", "Egg", listOf("Wool", "Meat", "Feather"), "rel_produces"),
        analogy("Carpenter", "Wood", "Mason", "Brick", listOf("Cloth", "Paper", "Glass"), "rel_material_of_trade"),
        analogy("Eye", "See", "Ear", "Hear", listOf("Speak", "Smell", "Touch"), "rel_organ_function"),
        analogy("Triangle", "Three", "Square", "Four", listOf("Five", "Two", "Six"), "rel_number_of_sides"),
        analogy("Seed", "Plant", "Egg", "Bird", listOf("Tree", "Fish", "Frog"), "rel_grows_into"),
        analogy("Sculptor", "Statue", "Author", "Book", listOf("Brush", "Canvas", "Chisel"), "rel_creates"),
        analogy("Thermometer", "Temperature", "Clock", "Time", listOf("Speed", "Length", "Weight"), "rel_measures"),
        analogy("Chapter", "Book", "Scene", "Play", listOf("Actor", "Stage", "Line"), "rel_part_of"),
    )

    val oddOneOuts: List<VerbalItem> = listOf(
        oddOneOut("Carrot", listOf("Apple", "Banana", "Mango"), "cat_vegetables", "cat_fruits"),
        oddOneOut("Sparrow", listOf("Dog", "Cat", "Horse"), "cat_birds", "cat_mammals"),
        oddOneOut("Circle", listOf("Red", "Blue", "Green"), "cat_shapes", "cat_colours"),
        oddOneOut("Spoon", listOf("Chair", "Table", "Sofa"), "cat_cutlery", "cat_furniture"),
        oddOneOut("Oak", listOf("Rose", "Tulip", "Daisy"), "cat_trees", "cat_flowers"),
        oddOneOut("March", listOf("Monday", "Tuesday", "Friday"), "cat_months", "cat_weekdays"),
        oddOneOut("Metre", listOf("Kilogram", "Gram", "Tonne"), "cat_length_units", "cat_mass_units"),
        oddOneOut("Trumpet", listOf("Violin", "Guitar", "Piano"), "cat_wind_instruments", "cat_string_instruments"),
        oddOneOut("Boxing", listOf("Cricket", "Hockey", "Football"), "cat_individual_sports", "cat_team_sports"),
        oddOneOut("Book", listOf("Pen", "Pencil", "Eraser"), "cat_reading_material", "cat_writing_tools"),
        oddOneOut("Goat", listOf("Hen", "Duck", "Parrot"), "cat_four_legged_animals", "cat_birds"),
        oddOneOut("Cube", listOf("Triangle", "Square", "Circle"), "cat_solid_shapes", "cat_flat_shapes"),
    )

    val opposites: List<VerbalItem> = listOf(
        opposite("Big", "Small", listOf("Large", "Huge", "Tall")),
        opposite("Hot", "Cold", listOf("Warm", "Boiling", "Wet")),
        opposite("Fast", "Slow", listOf("Quick", "Rapid", "Late")),
        opposite("Happy", "Sad", listOf("Glad", "Cheerful", "Calm")),
        opposite("Rich", "Poor", listOf("Wealthy", "Costly", "Lucky")),
        opposite("Brave", "Cowardly", listOf("Bold", "Strong", "Fearless")),
        opposite("Ancient", "Modern", listOf("Old", "Historic", "Antique")),
        opposite("Generous", "Selfish", listOf("Kind", "Wealthy", "Friendly")),
        opposite("Empty", "Full", listOf("Blank", "Open", "Clear")),
        opposite("Victory", "Defeat", listOf("Win", "Success", "Triumph")),
        opposite("Expand", "Contract", listOf("Grow", "Spread", "Widen")),
        opposite("Transparent", "Opaque", listOf("Clear", "Bright", "Thin")),
    )

    val synonyms: List<VerbalItem> = listOf(
        synonym("Big", "Large", listOf("Small", "Tiny", "Short")),
        synonym("Fast", "Quick", listOf("Slow", "Late", "Lazy")),
        synonym("Smart", "Clever", listOf("Dull", "Quiet", "Rude")),
        synonym("Begin", "Start", listOf("End", "Stop", "Pause")),
        synonym("Finish", "End", listOf("Begin", "Start", "Delay")),
        synonym("Brave", "Courageous", listOf("Timid", "Weak", "Shy")),
        synonym("Angry", "Furious", listOf("Calm", "Happy", "Tired")),
        synonym("Tired", "Exhausted", listOf("Fresh", "Awake", "Strong")),
        synonym("Rich", "Wealthy", listOf("Poor", "Cheap", "Broke")),
        synonym("Strange", "Odd", listOf("Normal", "Familiar", "Common")),
        synonym("Polite", "Courteous", listOf("Rude", "Harsh", "Cold")),
        synonym("Abundant", "Plentiful", listOf("Scarce", "Rare", "Costly")),
    )
}

private fun analogy(
    first: String,
    second: String,
    third: String,
    answer: String,
    wrong: List<String>,
    relationKey: String,
): VerbalItem {
    val correct = Message.Literal(answer)
    return VerbalItem(
        text = Message.Resource(
            key = "verbal_analogy_question",
            args = listOf(Message.Literal(first), Message.Literal(second), Message.Literal(third)),
        ),
        options = wrong.map { Message.Literal(it) } + correct,
        correct = correct,
        explanation = Message.Resource(
            key = "verbal_analogy_explain",
            args = listOf(
                Message.Literal(first),
                Message.Literal(second),
                Message.Literal(third),
                correct,
                Message.Resource(relationKey),
            ),
        ),
    )
}

private fun oddOneOut(
    odd: String,
    others: List<String>,
    oddCategoryKey: String,
    othersCategoryKey: String,
): VerbalItem {
    val correct = Message.Literal(odd)
    return VerbalItem(
        text = Message.Resource("verbal_odd_question"),
        options = others.map { Message.Literal(it) } + correct,
        correct = correct,
        explanation = Message.Resource(
            key = "verbal_odd_explain",
            args = listOf(
                correct,
                Message.Resource(oddCategoryKey),
                Message.Resource(othersCategoryKey),
            ),
        ),
    )
}

private fun opposite(word: String, answer: String, wrong: List<String>): VerbalItem {
    val correct = Message.Literal(answer)
    return VerbalItem(
        text = Message.Resource("verbal_opposite_question", listOf(Message.Literal(word))),
        options = wrong.map { Message.Literal(it) } + correct,
        correct = correct,
        explanation = Message.Resource(
            key = "verbal_opposite_explain",
            args = listOf(Message.Literal(word), correct),
        ),
    )
}

private fun synonym(word: String, answer: String, wrong: List<String>): VerbalItem {
    val correct = Message.Literal(answer)
    return VerbalItem(
        text = Message.Resource("verbal_synonym_question", listOf(Message.Literal(word))),
        options = wrong.map { Message.Literal(it) } + correct,
        correct = correct,
        explanation = Message.Resource(
            key = "verbal_synonym_explain",
            args = listOf(Message.Literal(word), correct),
        ),
    )
}
