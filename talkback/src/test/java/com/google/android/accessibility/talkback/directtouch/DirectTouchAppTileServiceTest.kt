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

import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.service.quicksettings.Tile
import com.google.android.accessibility.utils.SharedPreferencesUtils
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DirectTouchAppTileServiceTest {
  private lateinit var tileService: DirectTouchAppTileService

  @Before
  fun setUp() {
    tileService = Robolectric.setupService(DirectTouchAppTileService::class.java)
    val info = PackageInfo()
    info.packageName = GAME
    info.applicationInfo =
      ApplicationInfo().apply {
        packageName = GAME
        name = "Game"
        nonLocalizedLabel = "Blind Quest"
      }
    shadowOf(tileService.packageManager).installPackage(info)
  }

  @After
  fun tearDown() {
    DirectTouchFrontApp.packageName = null
  }

  @Test
  fun withNoAppInFrontTheTileCannotBeUsed() {
    tileService.onStartListening()
    tileService.onClick()

    assertEquals(Tile.STATE_UNAVAILABLE, tileService.qsTile.state)
  }

  @Test
  fun theTileTurnsTheAppInFrontOnAndOff() {
    DirectTouchFrontApp.packageName = GAME
    val prefs = SharedPreferencesUtils.getSharedPreferences(tileService)

    tileService.onStartListening()
    assertEquals(Tile.STATE_INACTIVE, tileService.qsTile.state)
    assertEquals("Blind Quest", tileService.qsTile.subtitle.toString())

    tileService.onClick()
    assertTrue(DirectTouchSettings.isAppEnabled(prefs, GAME))
    assertEquals(Tile.STATE_ACTIVE, tileService.qsTile.state)

    tileService.onClick()
    assertFalse(DirectTouchSettings.isAppEnabled(prefs, GAME))
    assertEquals(Tile.STATE_INACTIVE, tileService.qsTile.state)
  }

  private companion object {
    const val GAME = "com.example.game"
  }
}
