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

package com.google.android.accessibility.talkback.selector

import android.content.Context
import android.content.SharedPreferences
import com.google.android.accessibility.talkback.scripting.ScriptReadingControl
import com.google.android.accessibility.talkback.selector.SelectorController.SELECTOR_SETTINGS
import com.google.android.accessibility.talkback.selector.SelectorController.Setting
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ReadingControlOrderTest {
  private val context: Context = RuntimeEnvironment.getApplication()
  private val prefs: SharedPreferences = context.getSharedPreferences("order", Context.MODE_PRIVATE)
  private val script = ScriptReadingControl("my-script/prices", "Prices") {}
  private val some =
    listOf(Setting.GRANULARITY_CHARACTERS, Setting.GRANULARITY_WORDS, Setting.SPEECH_RATE)

  @Before
  fun clear() {
    prefs.edit().clear().commit()
  }

  private fun sort(
    settings: List<Setting> = some,
    scripts: List<ScriptReadingControl> = listOf(script),
  ) = ReadingControlOrder.sort(context, prefs, settings, scripts)

  private fun save(vararg shown: String) =
    ReadingControlOrder.save(context, prefs, shown.toList(), listOf(script.key))

  private fun step(current: String, isNext: Boolean, vararg only: String) =
    ReadingControlOrder.step(listOf("a", "b", "c", "d"), current, isNext, only.toSet())

  @Test
  fun aStepPassesOverTheControlsThatAreNotAllowed() {
    assertEquals("d", step("a", true, "a", "d"))
    assertEquals("a", step("d", false, "a", "d"))
    assertEquals("b", step("a", true, "a", "b", "c", "d"))
  }

  @Test
  fun aStepGoesAroundAtTheEnds() {
    assertEquals("a", step("d", true, "a", "d"))
    assertEquals("d", step("a", false, "a", "d"))
    assertEquals("b", step("c", true, "b"))
    assertEquals("b", step("b", true, "b"))
  }

  @Test
  fun aStepFromAControlThatIsNotAvailableStartsAtTheEnd() {
    assertEquals("a", step("gone", true, "a", "d"))
    assertEquals("d", step("gone", false, "a", "d"))
    assertEquals(null, step("a", true, "gone"))
  }

  @Test
  fun withNothingSavedTheOrderIsTheDefaultWithScriptsLast() {
    assertEquals(
      SELECTOR_SETTINGS.map { it.name } + script.key,
      sort(settings = SELECTOR_SETTINGS),
    )
    assertFalse(prefs.contains("pref_selector_order"))
  }

  @Test
  fun aMovedControlAndAScriptsControlKeepTheirNewPlaces() {
    save("SPEECH_RATE", script.key, "GRANULARITY_WORDS", "GRANULARITY_CHARACTERS")
    assertEquals(
      listOf("SPEECH_RATE", script.key, "GRANULARITY_WORDS", "GRANULARITY_CHARACTERS"),
      sort(),
    )
  }

  @Test
  fun aScriptsControlKeepsItsPlaceWhileTheScriptIsOff() {
    save(script.key, "GRANULARITY_CHARACTERS", "GRANULARITY_WORDS", "SPEECH_RATE")
    // Saved again while the script is off.
    ReadingControlOrder.save(
      context,
      prefs,
      listOf("GRANULARITY_WORDS", "GRANULARITY_CHARACTERS", "SPEECH_RATE"),
      emptyList(),
    )
    assertEquals(
      listOf(script.key, "GRANULARITY_WORDS", "GRANULARITY_CHARACTERS", "SPEECH_RATE"),
      sort(),
    )
  }

  @Test
  fun aControlThatIsOffKeepsItsPlaceWhenOthersMove() {
    assertEquals(
      listOf("c", "off", "a", "b"),
      ReadingControlOrder.withNewOrder(listOf("a", "off", "b", "c"), listOf("c", "a", "b")),
    )
  }

  @Test
  fun newControlsGoAfterTheirDefaultNeighborAndNewScriptsToTheEnd() {
    assertEquals(
      listOf("new first", "c", "a", "new", "newer", "x", "script"),
      ReadingControlOrder.merge(
        saved = listOf("c", "a", "x"),
        builtIn = listOf("new first", "a", "new", "newer", "c"),
        scripts = listOf("script"),
      ),
    )
  }

  @Test
  fun restoringTheDefaultForgetsTheOrder() {
    save("SPEECH_RATE", "GRANULARITY_WORDS", "GRANULARITY_CHARACTERS", script.key)
    assertTrue(prefs.contains("pref_selector_order"))
    ReadingControlOrder.restoreDefault(context, prefs)
    assertEquals(
      listOf("GRANULARITY_CHARACTERS", "GRANULARITY_WORDS", "SPEECH_RATE", script.key),
      sort(),
    )
  }
}
