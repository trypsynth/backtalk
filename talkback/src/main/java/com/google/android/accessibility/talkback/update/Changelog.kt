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

import android.content.Context
import androidx.annotation.VisibleForTesting
import com.google.android.libraries.accessibility.utils.log.LogUtils
import java.io.IOException

/**
 * The notes for stable releases, which a person writes in CHANGELOG.md at the top of the
 * repository. The build puts that file in the app, for What's new in settings, and the stable
 * release workflow copies its sections into the release that [UpdateChecker] reads.
 */
object Changelog {
  private const val TAG = "Changelog"
  private const val ASSET = "changelog.md"

  /** A release's notes. [build] is known only for sections that came from a GitHub release. */
  data class Section(val version: String, val build: Int?, val notes: List<String>)

  // "## 0.2.0" in the repository's file, and "## 0.2.0 (build 600)" in a release.
  private val HEADING = Regex("""##\s+(\S+)(?:\s+\(build\s+(\d+)\))?""")

  /**
   * Reads the sections of [text], in its order. A note is a line that starts with "- " in the
   * repository's file and with "* " in a release, where "- " lines are the list of commits that
   * builds from before these notes read.
   */
  @VisibleForTesting
  fun parse(text: String, bullet: String): List<Section> {
    val sections = mutableListOf<Section>()
    var version: String? = null
    var build: Int? = null
    var notes = mutableListOf<String>()
    fun close() {
      version?.let { sections += Section(it, build, notes) }
    }
    for (line in text.lines().map { it.trim() }) {
      val heading = HEADING.matchEntire(line)
      when {
        heading != null -> {
          close()
          version = heading.groupValues[1]
          build = heading.groupValues[2].toIntOrNull()
          notes = mutableListOf()
        }
        version != null && line.startsWith(bullet) -> notes += line.removePrefix(bullet).trim()
      }
    }
    close()
    return sections
  }

  /** The sections of a GitHub release's notes that have a build number and at least one note. */
  fun ofRelease(body: String): List<Section> =
    parse(body, "* ").filter { it.build != null && it.notes.isNotEmpty() }

  /**
   * The newest notes in this build: those of its own version, or of the next one in a development
   * build. Null if the build has none.
   */
  fun current(context: Context): Section? =
    try {
      context.assets.open(ASSET).bufferedReader().use { parse(it.readText(), "- ") }
        .firstOrNull { it.notes.isNotEmpty() }
    } catch (e: IOException) {
      LogUtils.w(TAG, "This build has no changelog: %s", e)
      null
    }
}
