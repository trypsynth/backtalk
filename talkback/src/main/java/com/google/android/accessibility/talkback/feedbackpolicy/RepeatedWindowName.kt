/*
 * Copyright 2026 Backtalk contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.android.accessibility.talkback.feedbackpolicy

/**
 * Tells when a window name was just spoken for the same window, so that it isn't spoken again.
 *
 * An app can report the same title several times in a row as it moves through its own screens,
 * and each one would be read. A name counts as repeated when the last name spoken was the same,
 * ignoring case, for the same window, less than [REPEAT_MS] ago. A different name in between, or
 * another window such as a dialog that opens again, is spoken.
 */
class RepeatedWindowName {
  private var lastWindowId = NO_WINDOW
  private var lastName: String? = null
  private var lastMs = 0L

  /** Records the name, and returns whether it repeats the one before it. */
  fun isRepeated(windowId: Int, name: CharSequence?, nowMs: Long): Boolean {
    val text = name?.toString()?.trim()?.lowercase()
    if (windowId == NO_WINDOW || text.isNullOrEmpty()) {
      lastName = null
      return false
    }
    val repeated = windowId == lastWindowId && text == lastName && nowMs - lastMs < REPEAT_MS
    lastWindowId = windowId
    lastName = text
    lastMs = nowMs
    return repeated
  }

  companion object {
    const val REPEAT_MS = 3000L
    private const val NO_WINDOW = -1
  }
}
