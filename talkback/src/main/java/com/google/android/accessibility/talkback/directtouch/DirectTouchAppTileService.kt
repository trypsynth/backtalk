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

package com.google.android.accessibility.talkback.directtouch

import android.content.pm.PackageManager
import android.os.Build
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.google.android.accessibility.utils.SharedPreferencesUtils

/**
 * Quick settings tile that turns direct touch on or off for the app in front, the same as its
 * switch in the Apps list. Opening the shade takes touch back from the app, so the tile can be
 * reached either way (#508). The app is the one in front before the shade opened, and its name is
 * shown under the tile's label. With Backtalk off, there's no app, and the tile can't be used.
 */
class DirectTouchAppTileService : TileService() {
  override fun onStartListening() {
    refresh()
  }

  override fun onClick() {
    val app = DirectTouchFrontApp.packageName ?: return
    val prefs = SharedPreferencesUtils.getSharedPreferences(this)
    DirectTouchSettings.setAppEnabled(prefs, app, !DirectTouchSettings.isAppEnabled(prefs, app))
    refresh()
  }

  private fun refresh() {
    val tile = qsTile ?: return
    val app = DirectTouchFrontApp.packageName
    val prefs = SharedPreferencesUtils.getSharedPreferences(this)
    tile.state =
      when {
        app == null -> Tile.STATE_UNAVAILABLE
        DirectTouchSettings.isAppEnabled(prefs, app) -> Tile.STATE_ACTIVE
        else -> Tile.STATE_INACTIVE
      }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      tile.subtitle = app?.let { appName(it) }
    }
    tile.updateTile()
  }

  private fun appName(packageName: String): CharSequence =
    try {
      packageManager.getApplicationLabel(packageManager.getApplicationInfo(packageName, 0))
    } catch (e: PackageManager.NameNotFoundException) {
      packageName
    }
}

/**
 * The app that was last in front while Backtalk runs, not counting System UI, which shows the
 * shade, and Backtalk itself. [DirectTouchController] keeps it, on the main thread.
 */
object DirectTouchFrontApp {
  @Volatile var packageName: String? = null
}
