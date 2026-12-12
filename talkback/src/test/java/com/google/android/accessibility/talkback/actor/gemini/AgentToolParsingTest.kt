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

package com.google.android.accessibility.talkback.actor.gemini

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AgentToolParsingTest {

  @Test
  fun functionCallPartIsParsedWithItsArgsAndSignature() {
    val response =
      JSONObject(
        """
        {"candidates":[{"finishReason":"STOP","content":{"role":"model","parts":[
          {"functionCall":{"name":"focus_node","args":{"nodeId":7}},
           "thoughtSignature":"sig-123"}]}}]}
        """.trimIndent())
    val parsed = DataFieldUtils.parseGeminiResponse(response)
    assertEquals("focus_node", parsed.functionName())
    assertEquals(7, JSONObject(parsed.functionArgs()).getInt("nodeId"))
    assertEquals("sig-123", parsed.thoughtSignature())
    assertNull(parsed.text())
  }

  @Test
  fun plainTextPartsStillConcatenate() {
    val response =
      JSONObject(
        """
        {"candidates":[{"finishReason":"STOP","content":{"role":"model","parts":[
          {"text":"Hello "},{"text":"world"}]}}]}
        """.trimIndent())
    val parsed = DataFieldUtils.parseGeminiResponse(response)
    assertEquals("Hello world", parsed.text())
    assertNull(parsed.functionName())
  }
}
