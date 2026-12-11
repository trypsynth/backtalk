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
package com.google.android.accessibility.utils.output

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import com.google.android.libraries.accessibility.utils.log.LogUtils

/**
 * Keeps the screen on with a window that asks for it, as a video player's window does.
 *
 * A screen wake lock is not enough: some phones, such as Samsung's, only honor one while its app is
 * the one in front, so the screen stayed on while speaking in Backtalk's own screens and turned off
 * in every other app. A window's request holds whichever app is in front.
 *
 * The window is one transparent pixel that takes no touches. It is added once and stays, and only
 * its request changes, so that speaking doesn't add and remove a window each time, which apps and
 * Backtalk itself would hear of as the windows changing.
 */
class ScreenOnWindow(context: Context) {
  private val service = context as? AccessibilityService
  private val handler = Handler(Looper.getMainLooper())
  private var view: View? = null
  private var params: WindowManager.LayoutParams? = null
  private var keeping = false
  private val turnOff = Runnable { set(false) }

  /** Keeps the screen on from now, or lets it turn off again. Safe from any thread. */
  fun keepScreenOn(on: Boolean) {
    if (service == null) return
    handler.post {
      handler.removeCallbacks(turnOff)
      if (on) {
        set(true)
        // Speech that never reports its end must not keep the screen on for good.
        handler.postDelayed(turnOff, MAX_MS)
      } else {
        // Long speech is spoken in pieces, and the next one starts right after one ends.
        handler.postDelayed(turnOff, RELEASE_DELAY_MS)
      }
    }
  }

  /** Removes the window. */
  fun shutdown() {
    if (service == null) return
    handler.post {
      handler.removeCallbacks(turnOff)
      val added = view ?: return@post
      view = null
      params = null
      keeping = false
      try {
        windowManager()?.removeViewImmediate(added)
      } catch (e: RuntimeException) {
        LogUtils.w(TAG, "Could not remove the window: %s", e)
      }
    }
  }

  private fun set(on: Boolean) {
    if (on == keeping) return
    val window = view ?: if (on) add() else null
    val attributes = params
    if (window == null || attributes == null) return
    attributes.flags =
      if (on) {
        attributes.flags or WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
      } else {
        attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON.inv()
      }
    try {
      windowManager()?.updateViewLayout(window, attributes)
      keeping = on
    } catch (e: RuntimeException) {
      LogUtils.w(TAG, "Could not change the window: %s", e)
    }
  }

  private fun add(): View? {
    val manager = windowManager() ?: return null
    val added = View(service)
    val attributes =
      WindowManager.LayoutParams(
          1,
          1,
          WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
          WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
          PixelFormat.TRANSLUCENT,
        )
        .apply {
          gravity = Gravity.TOP or Gravity.START
          title = "Backtalk screen on"
        }
    return try {
      manager.addView(added, attributes)
      view = added
      params = attributes
      added
    } catch (e: RuntimeException) {
      // The service isn't connected, or is going away. The wake lock is still held.
      LogUtils.w(TAG, "Could not add the window: %s", e)
      null
    }
  }

  private fun windowManager(): WindowManager? = service?.getSystemService(WindowManager::class.java)

  private companion object {
    const val TAG = "ScreenOnWindow"
    const val MAX_MS = 10 * 60 * 1000L
    const val RELEASE_DELAY_MS = 500L
  }
}
