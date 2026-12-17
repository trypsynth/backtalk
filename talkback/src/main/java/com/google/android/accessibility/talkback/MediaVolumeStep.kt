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

package com.google.android.accessibility.talkback

import android.media.AudioManager
import android.os.Build

/**
 * Raises or lowers the media volume by one step.
 *
 * On some phones, such as Samsung's, the media volume reads the same right after
 * `AudioManager.adjustStreamVolume` and changes a moment later. So whether the volume is at its
 * minimum or maximum is decided from the volume before the step, not from whether it changed.
 */
object MediaVolumeStep {
  /**
   * Moves the media volume one step.
   *
   * @return false if the volume is already at its minimum or maximum, or can't be changed, and
   *   true otherwise, even if the new volume can't be read yet
   */
  @JvmStatic
  fun step(audioManager: AudioManager, decrease: Boolean): Boolean {
    if (audioManager.isVolumeFixed) {
      return false
    }
    val stream = AudioManager.STREAM_MUSIC
    val before = audioManager.getStreamVolume(stream)
    val atLimit =
      if (decrease) {
        val min =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            audioManager.getStreamMinVolume(stream)
          } else {
            0
          }
        before <= min
      } else {
        before >= audioManager.getStreamMaxVolume(stream)
      }
    if (atLimit) {
      return false
    }
    audioManager.adjustStreamVolume(
      stream,
      if (decrease) AudioManager.ADJUST_LOWER else AudioManager.ADJUST_RAISE,
      0,
    )
    return true
  }
}
