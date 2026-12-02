package com.gaabasports.reasoningtest.ui.strings

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import com.gaabasports.reasoningtest.R
import com.gaabasports.reasoningtest.domain.Message

/**
 * Renders a domain [Message] with the app's string resources.
 *
 * The question generators never hold user-facing text; they emit keys plus arguments, and this is
 * the only place that turns them into sentences. Adding a translation is therefore a matter of
 * adding a `values-xx/strings.xml`, with no code change.
 */
fun Message.asString(context: Context): String = when (this) {
    is Message.Literal -> value

    is Message.Resource -> {
        val id = resourceId(key)
        if (args.isEmpty()) {
            context.getString(id)
        } else {
            context.getString(id, *args.map { it.asString(context) }.toTypedArray())
        }
    }

    is Message.Join -> parts.joinToString(separator) { it.asString(context) }
}

/** [asString] for use inside a composable. */
@Composable
@ReadOnlyComposable
fun Message.asString(): String = asString(LocalContext.current)

/**
 * Maps a message key to its string resource.
 *
 * Deliberately an exhaustive lookup over a `when`: a key that is not mapped here fails loudly in
 * development instead of rendering as an empty question, and the unit test suite already proves
 * that every key the generators emit exists in `strings.xml`.
 */
@StringRes
fun resourceId(key: String): Int = when (key) {
    "number_pattern_question" -> R.string.number_pattern_question
    "number_pattern_explain_add_constant" -> R.string.number_pattern_explain_add_constant
    "number_pattern_explain_subtract_constant" -> R.string.number_pattern_explain_subtract_constant
    "number_pattern_explain_multiply" -> R.string.number_pattern_explain_multiply
    "number_pattern_explain_growing_differences" -> R.string.number_pattern_explain_growing_differences
    "number_pattern_explain_squares" -> R.string.number_pattern_explain_squares
    "number_pattern_explain_fibonacci" -> R.string.number_pattern_explain_fibonacci
    "number_pattern_explain_alternating_add" -> R.string.number_pattern_explain_alternating_add
    "verbal_analogy_question" -> R.string.verbal_analogy_question
    "verbal_odd_question" -> R.string.verbal_odd_question
    "verbal_opposite_question" -> R.string.verbal_opposite_question
    "verbal_synonym_question" -> R.string.verbal_synonym_question
    "verbal_analogy_explain" -> R.string.verbal_analogy_explain
    "verbal_odd_explain" -> R.string.verbal_odd_explain
    "verbal_opposite_explain" -> R.string.verbal_opposite_explain
    "verbal_synonym_explain" -> R.string.verbal_synonym_explain
    "rel_part_of" -> R.string.rel_part_of
    "rel_young_of" -> R.string.rel_young_of
    "rel_place_of_work" -> R.string.rel_place_of_work
    "rel_used_to" -> R.string.rel_used_to
    "rel_produces" -> R.string.rel_produces
    "rel_material_of_trade" -> R.string.rel_material_of_trade
    "rel_organ_function" -> R.string.rel_organ_function
    "rel_number_of_sides" -> R.string.rel_number_of_sides
    "rel_grows_into" -> R.string.rel_grows_into
    "rel_creates" -> R.string.rel_creates
    "rel_measures" -> R.string.rel_measures
    "cat_vegetables" -> R.string.cat_vegetables
    "cat_fruits" -> R.string.cat_fruits
    "cat_birds" -> R.string.cat_birds
    "cat_mammals" -> R.string.cat_mammals
    "cat_shapes" -> R.string.cat_shapes
    "cat_colours" -> R.string.cat_colours
    "cat_cutlery" -> R.string.cat_cutlery
    "cat_furniture" -> R.string.cat_furniture
    "cat_trees" -> R.string.cat_trees
    "cat_flowers" -> R.string.cat_flowers
    "cat_months" -> R.string.cat_months
    "cat_weekdays" -> R.string.cat_weekdays
    "cat_length_units" -> R.string.cat_length_units
    "cat_mass_units" -> R.string.cat_mass_units
    "cat_wind_instruments" -> R.string.cat_wind_instruments
    "cat_string_instruments" -> R.string.cat_string_instruments
    "cat_individual_sports" -> R.string.cat_individual_sports
    "cat_team_sports" -> R.string.cat_team_sports
    "cat_reading_material" -> R.string.cat_reading_material
    "cat_writing_tools" -> R.string.cat_writing_tools
    "cat_four_legged_animals" -> R.string.cat_four_legged_animals
    "cat_solid_shapes" -> R.string.cat_solid_shapes
    "cat_flat_shapes" -> R.string.cat_flat_shapes
    "logic_ordering_clue" -> R.string.logic_ordering_clue
    "logic_ordering_ask" -> R.string.logic_ordering_ask
    "logic_ordering_explain" -> R.string.logic_ordering_explain
    "ordering_pos_tallest" -> R.string.ordering_pos_tallest
    "ordering_pos_shortest" -> R.string.ordering_pos_shortest
    "ordering_pos_second_tallest" -> R.string.ordering_pos_second_tallest
    "ordering_pos_second_shortest" -> R.string.ordering_pos_second_shortest
    "logic_day_question_future" -> R.string.logic_day_question_future
    "logic_day_question_past" -> R.string.logic_day_question_past
    "logic_day_explain_future" -> R.string.logic_day_explain_future
    "logic_day_explain_past" -> R.string.logic_day_explain_past
    "day_monday" -> R.string.day_monday
    "day_tuesday" -> R.string.day_tuesday
    "day_wednesday" -> R.string.day_wednesday
    "day_thursday" -> R.string.day_thursday
    "day_friday" -> R.string.day_friday
    "day_saturday" -> R.string.day_saturday
    "day_sunday" -> R.string.day_sunday
    "syl_all_are" -> R.string.syl_all_are
    "syl_none_are" -> R.string.syl_none_are
    "syl_some_are" -> R.string.syl_some_are
    "syl_this_is_not" -> R.string.syl_this_is_not
    "syl_named_is" -> R.string.syl_named_is
    "syl_named_is_not" -> R.string.syl_named_is_not
    "syl_if_then" -> R.string.syl_if_then
    "syl_statement" -> R.string.syl_statement
    "syl_concl_one_of" -> R.string.syl_concl_one_of
    "syl_concl_not_one_of" -> R.string.syl_concl_not_one_of
    "syl_concl_undetermined" -> R.string.syl_concl_undetermined
    "syl_explain_chain_all" -> R.string.syl_explain_chain_all
    "syl_explain_none_chain" -> R.string.syl_explain_none_chain
    "syl_explain_some_all" -> R.string.syl_explain_some_all
    "syl_explain_tollens_terms" -> R.string.syl_explain_tollens_terms
    "syl_explain_ponens_terms" -> R.string.syl_explain_ponens_terms
    "syl_explain_tollens_clauses" -> R.string.syl_explain_tollens_clauses
    "syl_ask" -> R.string.syl_ask
    "syl_explain_undetermined" -> R.string.syl_explain_undetermined
    "ps_word_item" -> R.string.ps_word_item
    "ps_word_rupees" -> R.string.ps_word_rupees
    "ps_word_sweets" -> R.string.ps_word_sweets
    "ps_price_question" -> R.string.ps_price_question
    "ps_price_explain" -> R.string.ps_price_explain
    "ps_sharing_question" -> R.string.ps_sharing_question
    "ps_sharing_explain" -> R.string.ps_sharing_explain
    "ps_speed_question_distance" -> R.string.ps_speed_question_distance
    "ps_speed_explain_distance" -> R.string.ps_speed_explain_distance
    "ps_speed_question_time" -> R.string.ps_speed_question_time
    "ps_speed_explain_time" -> R.string.ps_speed_explain_time
    "ps_total_question_three_events" -> R.string.ps_total_question_three_events
    "ps_total_explain_three_events" -> R.string.ps_total_explain_three_events
    "ps_total_question_four_events" -> R.string.ps_total_question_four_events
    "ps_total_explain_four_events" -> R.string.ps_total_explain_four_events
    "ps_discount_question" -> R.string.ps_discount_question
    "ps_discount_explain" -> R.string.ps_discount_explain
    "ps_workrate_question" -> R.string.ps_workrate_question
    "ps_workrate_explain" -> R.string.ps_workrate_explain
    "ps_age_question_gap" -> R.string.ps_age_question_gap
    "ps_age_explain_gap" -> R.string.ps_age_explain_gap
    "ps_age_question_ratio" -> R.string.ps_age_question_ratio
    "ps_age_explain_ratio" -> R.string.ps_age_explain_ratio
    "level_easy" -> R.string.level_easy
    "level_easy_description" -> R.string.level_easy_description
    "level_medium" -> R.string.level_medium
    "level_medium_description" -> R.string.level_medium_description
    "level_hard" -> R.string.level_hard
    "level_hard_description" -> R.string.level_hard_description
    "rating_excellent" -> R.string.rating_excellent
    "rating_excellent_comment" -> R.string.rating_excellent_comment
    "rating_above_average" -> R.string.rating_above_average
    "rating_above_average_comment" -> R.string.rating_above_average_comment
    "rating_average" -> R.string.rating_average
    "rating_average_comment" -> R.string.rating_average_comment
    "rating_keep_practicing" -> R.string.rating_keep_practicing
    "rating_keep_practicing_comment" -> R.string.rating_keep_practicing_comment
    "section_number_pattern" -> R.string.section_number_pattern
    "section_verbal" -> R.string.section_verbal
    "section_logic" -> R.string.section_logic
    "section_problem_solving" -> R.string.section_problem_solving
    else -> error("No string resource is mapped for message key \"$key\"")
}
