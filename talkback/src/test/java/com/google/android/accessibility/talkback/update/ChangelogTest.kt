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

package com.google.android.accessibility.talkback.update

import java.io.File
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ChangelogTest {
  // As the stable release workflow writes it.
  private val stableBody =
    """
    build: 600

    ## 0.2.0 (build 600)

    * Numbers can be read as digits
    * Gestures for one app

    ## 0.1.0 (build 541)

    * The first stable release

    <details><summary>All changes to the code</summary>

    - ccccccc Add digits
    - bbbbbbb Add app gestures
    - aaaaaaa Stable channel

    </details>
    """
      .trimIndent()

  private fun release(body: String): String =
    JSONObject()
      .put("body", body)
      .put(
        "assets",
        JSONArray()
          .put(
            JSONObject()
              .put("name", "backtalk.apk")
              .put("browser_download_url", "https://example.com/backtalk.apk")
          ),
      )
      .toString()

  @Test
  fun updateShowsTheNotesOfReleasesNewerThanThisBuild() {
    val fromLastStable = UpdateChecker.parseRelease(release(stableBody), 541, "aaaaaaa0")
    assertEquals(listOf("Numbers can be read as digits", "Gestures for one app"), fromLastStable!!.changes)

    val fromBeforeThat = UpdateChecker.parseRelease(release(stableBody), 500, "0000000")
    assertEquals(
      listOf("Numbers can be read as digits", "Gestures for one app", "The first stable release"),
      fromBeforeThat!!.changes,
    )
  }

  @Test
  fun updateFromADevelopmentBuildBetweenReleasesShowsTheNewReleasesNotes() {
    val update = UpdateChecker.parseRelease(release(stableBody), 570, "bbbbbbb0")
    assertEquals(listOf("Numbers can be read as digits", "Gestures for one app"), update!!.changes)
  }

  @Test
  fun releaseWithoutNotesStillShowsItsCommits() {
    val body = "build: 600\n\n- ccccccc Add digits\n- aaaaaaa Stable channel"
    val update = UpdateChecker.parseRelease(release(body), 599, "aaaaaaa0")
    assertEquals(listOf("Add digits"), update!!.changes)
  }

  @Test
  fun notesNeedABuildNumberInARelease() {
    val body = "build: 600\n\n## 0.2.0\n\n* A note\n\n- ccccccc Add digits\n- aaaaaaa Stable channel"
    val update = UpdateChecker.parseRelease(release(body), 599, "aaaaaaa0")
    assertEquals(listOf("Add digits"), update!!.changes)
  }

  @Test
  fun readsTheRepositorysFile() {
    val text = "# What's new\n\nIntro with - a dash.\n\n## 0.2.0\n\n- One\n- Two\n\n## 0.1.0\n\n- First\n"
    val sections = Changelog.parse(text, "- ")
    assertEquals(listOf("0.2.0", "0.1.0"), sections.map { it.version })
    assertEquals(listOf("One", "Two"), sections[0].notes)
    assertEquals(null, sections[0].build)
  }

  /** The stable release workflow refuses a version with no notes, so this catches a broken file. */
  @Test
  fun theRealChangelogHasNotesUnderEveryVersion() {
    val file = sequenceOf("../CHANGELOG.md", "CHANGELOG.md").map(::File).first { it.exists() }
    val sections = Changelog.parse(file.readText(), "- ")
    assertTrue(sections.isNotEmpty())
    for (section in sections) {
      assertTrue("${section.version} is not a version", Regex("""\d+\.\d+\.\d+""").matches(section.version))
      assertTrue("${section.version} has no notes", section.notes.isNotEmpty())
    }
  }
}
