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

package com.google.android.accessibility.talkback.eventprocessor

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChinesePhoneticLettersTest {
  @Test
  fun simplifiedChineseUsesTheZhCnTable() {
    for (tag in listOf("zh-CN", "zh-Hans-CN", "zh-Hans", "zh-SG", "zh-Hans-SG")) {
      assertEquals(tag, "zh-CN", ChinesePhoneticLetters.tableLocale(tag))
    }
  }

  @Test
  fun taiwanUsesTheZhTwTable() {
    assertEquals("zh-TW", ChinesePhoneticLetters.tableLocale("zh-TW"))
    assertEquals("zh-TW", ChinesePhoneticLetters.tableLocale("zh-Hant-TW"))
  }

  @Test
  fun otherLanguagesKeepTheirTag() {
    for (tag in listOf("zh", "zh-HK", "zh-Hant-HK", "en-US", "ja-JP", "sr-Latn-RS")) {
      assertEquals(tag, ChinesePhoneticLetters.tableLocale(tag))
    }
  }

  @Test
  fun theZhCnTableGetsTheSimplifiedDescriptions() {
    val map = mutableMapOf("a" to "alpha")

    ChinesePhoneticLetters.addSimplified(resources(), "zh-CN", map)

    assertEquals("alpha", map["a"])
    assertEquals("大小的大", map["大"])
    assertEquals("这里的这", map["这"])
    assertEquals("发展的发", map["发"])
    assertEquals("着急的着", map["着"])
    assertTrue(map.size > 10000)
  }

  @Test
  fun traditionalCharactersAreMarkedInTheZhCnTable() {
    val map = mutableMapOf<String, String>()

    ChinesePhoneticLetters.addSimplified(resources(), "zh-CN", map)

    assertEquals("头发的发，繁体字", map["髮"])
    assertEquals("发展的发，繁体字", map["發"])
    // Written in Simplified Chinese as well, so left to the zh table.
    assertNull(map["乾"])
  }

  @Test
  fun otherTablesAreLeftAlone() {
    val map = mutableMapOf("a" to "Alfa")

    ChinesePhoneticLetters.addSimplified(resources(), "zh-TW", map)
    ChinesePhoneticLetters.addSimplified(resources(), "zh", map)

    assertEquals(mapOf("a" to "Alfa"), map)
  }

  private fun resources() = RuntimeEnvironment.getApplication().resources
}
