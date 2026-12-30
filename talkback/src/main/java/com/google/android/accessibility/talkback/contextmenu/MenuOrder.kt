/*
 * Copyright 2026 Backtalk contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not
 * use this file except in compliance with the License. You may obtain a copy of
 * the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the
 * License for the specific language governing permissions and limitations under
 * the License.
 */

package com.google.android.accessibility.talkback.contextmenu

import android.content.Context
import android.content.SharedPreferences
import androidx.annotation.BoolRes
import androidx.annotation.StringRes
import androidx.core.content.edit
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.talkback.selector.ReadingControlOrder

/**
 * The order of the items in the Backtalk menu, which the user can change. Nothing is saved until the
 * user moves an item, so everyone else gets the order that [TalkbackMenuProcessor] gives the items.
 */
object MenuOrder {
  private const val SEPARATOR = "\n"

  /**
   * An item of the menu, in the default order. The names are saved, so don't change them. [showKey]
   * is the setting that turns the item on, and [itemIds] are the ids it can have in the menu.
   */
  enum class Entry(
    @StringRes val showKey: Int?,
    @BoolRes val showDefault: Int?,
    vararg val itemIds: Int,
  ) {
    TYPO_SUGGESTIONS(
      R.string.pref_show_context_menu_typo_suggestions_setting_key,
      R.bool.pref_show_context_menu_typo_suggestions_default,
      R.id.typo_suggestions_menu,
    ),
    ACTIONS(
      R.string.pref_show_context_menu_custom_action_setting_key,
      R.bool.pref_show_context_menu_custom_action_default,
      R.id.custom_action_menu,
    ),
    DIRECT_CLICK(
      R.string.pref_show_context_menu_direct_click_setting_key,
      R.bool.pref_show_context_menu_direct_click_default,
      R.id.direct_click_once,
    ),
    /** Every command that scripts add. They come and go with the app, so they move together. */
    SCRIPT_COMMANDS(null, null, R.id.script_command),
    PAGE_NAVIGATION(
      R.string.pref_show_context_menu_page_navigation_setting_key,
      R.bool.pref_show_context_menu_page_navigation_default,
      R.id.viewpager_menu,
    ),
    LABELS(
      R.string.pref_show_context_menu_labeling_setting_key,
      R.bool.pref_show_context_menu_labeling_default,
      R.id.labeling_breakout_add_label,
      R.id.labeling_breakout_edit_label,
    ),
    DESCRIBE_IMAGE(
      R.string.pref_show_context_menu_image_caption_setting_key,
      R.bool.pref_show_context_menu_image_caption_default,
      R.id.image_caption_menu,
    ),
    DESCRIBE_SCREEN(
      R.string.pref_show_context_menu_summarize_view_setting_key,
      R.bool.pref_show_context_menu_summarize_view_default,
      R.id.summarize_view_menu,
    ),
    NAVIGATION(
      R.string.pref_show_context_menu_granularity_setting_key,
      R.bool.pref_show_context_menu_granularity_default,
      R.id.granularity_menu,
    ),
    READ_FROM_TOP(
      R.string.pref_show_context_menu_read_from_top_setting_key,
      R.bool.pref_show_context_menu_read_from_top_default,
      R.id.read_from_top,
    ),
    READ_FROM_CURRENT(
      R.string.pref_show_context_menu_read_from_current_setting_key,
      R.bool.pref_show_context_menu_read_from_current_default,
      R.id.read_from_current,
    ),
    COPY_LAST_PHRASE(
      R.string.pref_show_context_menu_copy_last_spoken_phrase_setting_key,
      R.bool.pref_show_context_menu_copy_last_spoken_phrase_default,
      R.id.copy_last_utterance_to_clipboard,
    ),
    APPEND_LAST_PHRASE(
      R.string.pref_show_context_menu_append_last_spoken_phrase_setting_key,
      R.bool.pref_show_context_menu_append_last_spoken_phrase_default,
      R.id.append_last_utterance_to_clipboard,
    ),
    SPELL_LAST_PHRASE(
      R.string.pref_show_context_menu_spell_last_spoken_phrase_setting_key,
      R.bool.pref_show_context_menu_spell_last_spoken_phrase_default,
      R.id.spell_last_utterance,
    ),
    REPEAT_LAST_PHRASE(
      R.string.pref_show_context_menu_repeat_last_spoken_phrase_setting_key,
      R.bool.pref_show_context_menu_repeat_last_spoken_phrase_default,
      R.id.repeat_last_utterance,
    ),
    TEXT_FORMATTING(
      R.string.pref_show_context_menu_text_formatting_setting_key,
      R.bool.pref_show_context_menu_text_formatting_default,
      R.id.text_formatting,
    ),
    VERBOSITY(
      R.string.pref_show_context_menu_verbosity_setting_key,
      R.bool.pref_show_context_menu_verbosity_default,
      R.id.verbosity,
    ),
    LANGUAGE(
      R.string.pref_show_context_menu_language_setting_key,
      R.bool.pref_show_context_menu_language_default,
      R.id.language_menu,
    ),
    EMOJI(
      R.string.pref_show_context_menu_emoji_setting_key,
      R.bool.pref_show_context_menu_emoji_default,
      R.id.emoji_menu,
    ),
    VOICE_PROFILE(
      R.string.pref_show_context_menu_voice_profile_setting_key,
      R.bool.pref_show_context_menu_voice_profile_default,
      R.id.voice_profile_menu,
    ),
    AUDIO_DUCKING(
      R.string.pref_show_context_menu_audio_ducking_setting_key,
      R.bool.pref_show_context_menu_audio_ducking_default,
      R.id.audio_ducking,
    ),
    SOUND_FEEDBACK(
      R.string.pref_show_context_menu_sound_feedback_setting_key,
      R.bool.pref_show_context_menu_sound_feedback_default,
      R.id.sound_feedback,
    ),
    VIBRATION_FEEDBACK(
      R.string.pref_show_context_menu_vibration_feedback_setting_key,
      R.bool.pref_show_context_menu_vibration_feedback_default,
      R.id.vibration_feedback,
    ),
    SCREEN_SEARCH(
      R.string.pref_show_context_menu_find_on_screen_setting_key,
      R.bool.pref_show_context_menu_find_on_screen_default,
      R.id.screen_search,
    ),
    HIDE_SCREEN(
      R.string.pref_show_context_menu_dim_or_brighten_setting_key,
      R.bool.pref_show_context_menu_dim_or_brighten_default,
      R.id.enable_dimming,
      R.id.disable_dimming,
    ),
    VOICE_COMMANDS(
      R.string.pref_show_context_menu_voice_commands_setting_key,
      R.bool.pref_show_context_menu_voice_commands_default,
      R.id.voice_commands,
    ),
    PAUSE_BACKTALK(
      R.string.pref_show_context_menu_pause_backtalk_setting_key,
      R.bool.pref_show_context_menu_pause_backtalk_default,
      R.id.pause_backtalk,
    ),
    KEYBOARD_SHORTCUTS(
      R.string.pref_show_context_menu_show_keyboard_shortcuts_setting_key,
      R.bool.pref_show_context_menu_show_keyboard_shortcuts_default,
      R.id.show_keyboard_shortcuts,
    ),
    BACKTALK_SETTINGS(
      R.string.pref_show_context_menu_talkback_settings_setting_key,
      R.bool.pref_show_context_menu_talkback_settings_default,
      R.id.talkback_settings,
    ),
    TTS_SETTINGS(
      R.string.pref_show_context_menu_tts_settings_setting_key,
      R.bool.pref_show_context_menu_tts_settings_default,
      R.id.tts_settings,
    ),
    SYSTEM_ACTIONS(
      R.string.pref_show_context_menu_system_action_setting_key,
      R.bool.pref_show_context_menu_system_action_default,
      R.id.window_menu,
    ),
    BRAILLE_DISPLAY_SETTINGS(
      R.string.pref_show_context_menu_braille_display_settings_setting_key,
      R.bool.pref_show_context_menu_braille_display_settings_default,
      R.id.braille_display_settings,
    ),
    INSPECT_ITEM(
      R.string.pref_show_context_menu_inspect_item_setting_key,
      R.bool.pref_show_context_menu_inspect_item_default,
      R.id.inspect_item,
    ),
    COPY_SCREEN_TREE(
      R.string.pref_show_context_menu_copy_screen_tree_setting_key,
      R.bool.pref_show_context_menu_copy_screen_tree_default,
      R.id.copy_screen_tree,
    ),
    TELL_TIME(
      R.string.pref_show_context_menu_control_telling_time_setting_key,
      R.bool.pref_show_context_menu_control_telling_time_default,
      R.id.enable_telling_time,
      R.id.disable_telling_time,
    ),
    APP_GESTURES(
      R.string.pref_show_context_menu_app_gestures_setting_key,
      R.bool.pref_show_context_menu_app_gestures_default,
      R.id.app_gestures,
    );

    /** Whether the user turned the item on. It can still be missing where it isn't useful. */
    fun isTurnedOn(context: Context, prefs: SharedPreferences): Boolean =
      showKey == null ||
        showDefault == null ||
        prefs.getBoolean(context.getString(showKey), context.resources.getBoolean(showDefault))
  }

  /** Every item, whether it's turned on or not, in the user's order. */
  fun all(context: Context, prefs: SharedPreferences): List<Entry> {
    val byName = Entry.entries.associateBy { it.name }
    return allNames(context, prefs).mapNotNull { byName[it] }
  }

  /** Puts [menu], which is in the default order, in the user's order. */
  @JvmStatic
  fun apply(context: Context, prefs: SharedPreferences, menu: ContextMenu) {
    if (!prefs.contains(key(context))) {
      return
    }
    val places = HashMap<Int, Int>()
    all(context, prefs).forEachIndexed { index, entry ->
      entry.itemIds.forEach { places[it] = index }
    }
    // Sorting keeps the order of items in the same place, such as the commands of scripts.
    menu.sortItems(compareBy { places[it.itemId] ?: Int.MAX_VALUE })
  }

  /** Saves the order after the user changed that of [shown]. The other items keep their places. */
  fun save(context: Context, prefs: SharedPreferences, shown: List<String>) {
    val order = ReadingControlOrder.withNewOrder(allNames(context, prefs), shown)
    prefs.edit { putString(key(context), order.joinToString(SEPARATOR)) }
  }

  /** Goes back to the default order. */
  fun restoreDefault(context: Context, prefs: SharedPreferences) =
    prefs.edit { remove(key(context)) }

  private fun allNames(context: Context, prefs: SharedPreferences): List<String> =
    ReadingControlOrder.merge(
      prefs.getString(key(context), null).orEmpty().split(SEPARATOR).filter { it.isNotEmpty() },
      Entry.entries.map { it.name },
      emptyList(),
    )

  private fun key(context: Context) = context.getString(R.string.pref_context_menu_order_key)
}
