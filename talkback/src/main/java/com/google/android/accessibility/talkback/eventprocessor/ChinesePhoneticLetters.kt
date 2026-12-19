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

import android.content.res.Resources
import com.google.android.accessibility.talkback.R
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.IOException
import java.util.Locale
import org.json.JSONException
import org.json.JSONObject

/**
 * Picks the table of phonetic_letters.json for Chinese, and adds Backtalk's descriptions of
 * Simplified characters to the zh-CN table, which has only the Latin letters. Traditional
 * characters are described there too, with "，繁体字" after the word, so that 髮 can be told from
 * 发.
 *
 * A phone set to Simplified Chinese usually gives its language as "zh-Hans-CN", and one set to
 * Traditional Chinese in Taiwan as "zh-Hant-TW". No table has those names, so the lookup fell back
 * to the zh table, which is written in Traditional characters. The descriptions are made by
 * tools/zh_cn_phonetic_letters.
 */
object ChinesePhoneticLetters {
  private const val TAG = "ChinesePhoneticLetters"
  private const val SIMPLIFIED = "zh-CN"
  private const val TAIWAN = "zh-TW"

  /** Returns the name of the table for the language with [languageTag]. */
  @JvmStatic
  fun tableLocale(languageTag: String): String {
    val locale = Locale.forLanguageTag(languageTag)
    if (locale.language != "zh") {
      return languageTag
    }
    return when {
      locale.script == "Hans" || locale.country == "CN" || locale.country == "SG" -> SIMPLIFIED
      locale.country == "TW" -> TAIWAN
      else -> languageTag
    }
  }

  /** Adds the descriptions in Simplified Chinese to [map] if it's the table for [locale]. */
  @JvmStatic
  fun addSimplified(resources: Resources, locale: String, map: MutableMap<String, String>) {
    if (locale != SIMPLIFIED) {
      return
    }
    try {
      val json =
        resources.openRawResource(R.raw.phonetic_letters_zh_cn).bufferedReader().use {
          it.readText()
        }
      val descriptions = JSONObject(json)
      for (char in descriptions.keys()) {
        map[char] = descriptions.getString(char)
      }
    } catch (e: IOException) {
      LogUtils.e(TAG, "Couldn't read the Simplified Chinese descriptions: %s", e)
    } catch (e: JSONException) {
      LogUtils.e(TAG, "Couldn't read the Simplified Chinese descriptions: %s", e)
    }
  }
}
