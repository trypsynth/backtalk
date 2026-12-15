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

package com.google.android.accessibility.talkback.compositor

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import com.google.android.accessibility.utils.FormFactorUtils
import com.google.android.accessibility.utils.Role
import com.google.android.accessibility.utils.monitor.CollectionState
import com.google.android.accessibility.utils.monitor.InputModeTracker
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Speak list info and Speak table info each cover one kind of collection, under container info. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CollectionInfoSettingsTest {
  class Service : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}

    override fun onInterrupt() {}
  }

  private class FixedRoleState : CollectionState() {
    var role = Role.ROLE_NONE

    override fun getCollectionRole(): Int = role
  }

  private val state = FixedRoleState()
  private lateinit var globals: GlobalVariables

  @Before
  fun setUp() {
    val service = Robolectric.setupService(Service::class.java)
    FormFactorUtils.initialize(service)
    globals = GlobalVariables(service, InputModeTracker(), state, null)
  }

  private fun speaks(role: Int): Boolean {
    state.role = role
    return globals.speakCollectionInfo
  }

  @Test
  fun everythingIsSpokenByDefault() {
    assertTrue(speaks(Role.ROLE_LIST))
    assertTrue(speaks(Role.ROLE_GRID))
    assertTrue(speaks(Role.ROLE_STAGGERED_GRID))
    assertTrue(speaks(Role.ROLE_PAGER))
    assertTrue(globals.speakContainerInfo)
  }

  @Test
  fun listsCanBeLeftOut() {
    globals.setSpeakListInfo(false)
    assertFalse(speaks(Role.ROLE_LIST))
    assertTrue(speaks(Role.ROLE_GRID))
    assertTrue(speaks(Role.ROLE_PAGER))
    assertTrue(globals.speakContainerInfo)
  }

  @Test
  fun tablesAndGridsCanBeLeftOut() {
    globals.setSpeakTableInfo(false)
    assertTrue(speaks(Role.ROLE_LIST))
    assertFalse(speaks(Role.ROLE_GRID))
    assertFalse(speaks(Role.ROLE_STAGGERED_GRID))
    assertTrue(speaks(Role.ROLE_PAGER))
  }

  @Test
  fun containerInfoOffLeavesOutEverything() {
    globals.setSpeakCollectionInfo(false)
    assertFalse(speaks(Role.ROLE_LIST))
    assertFalse(speaks(Role.ROLE_GRID))
    assertFalse(speaks(Role.ROLE_PAGER))
    assertFalse(globals.speakContainerInfo)
  }
}
