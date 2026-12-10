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

package com.google.android.accessibility.talkback.scripting

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScriptUpdatesTest {
  private val scripts =
    listOf("ai-reader.js", "youtube-actions.js", "yt.zip").map { SourceScript(it, "https://x/$it") }

  @Test
  fun theFileAScriptWasInstalledFromIsItsUpdate() {
    assertEquals("yt.zip", ScriptUpdates.pick(scripts, "youtube-actions", "yt.zip")?.file)
  }

  @Test
  fun otherwiseTheFileNamedAfterItsId() {
    assertEquals("youtube-actions.js", ScriptUpdates.pick(scripts, "youtube-actions", null)?.file)
    assertEquals("youtube-actions.js", ScriptUpdates.pick(scripts, "YouTube-Actions", "gone.js")?.file)
    assertNull(ScriptUpdates.pick(scripts, "whatsapp-messages", null))
  }

  @Test
  fun aSourcesSavedAddressNamesTheSameSource() {
    val source = ScriptSource.parse("github.com/trypsynth/backtalk-scripts/tree/dev/extra")!!
    assertEquals(source, ScriptSource.parse(source.address))
  }
}
