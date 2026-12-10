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

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RepeatedWindowNameTest {
  private val names = RepeatedWindowName()

  @Test
  fun sameNameForTheSameWindowSoonAfterIsRepeated() {
    assertFalse(names.isRepeated(7, "YouTube", 1000))
    assertTrue(names.isRepeated(7, " youtube ", 2500))
    // Each repeat counts from the one before it.
    assertTrue(names.isRepeated(7, "YouTube", 5000))
  }

  @Test
  fun sameNameAfterAPauseIsSpoken() {
    assertFalse(names.isRepeated(7, "YouTube", 1000))
    assertFalse(names.isRepeated(7, "YouTube", 1000 + RepeatedWindowName.REPEAT_MS))
  }

  @Test
  fun anotherNameInBetweenIsSpokenAndSoIsTheFirstNameAfterIt() {
    assertFalse(names.isRepeated(7, "Inbox", 1000))
    assertFalse(names.isRepeated(7, "Settings", 1500))
    assertFalse(names.isRepeated(7, "Inbox", 2000))
  }

  @Test
  fun sameNameForAnotherWindowIsSpoken() {
    assertFalse(names.isRepeated(7, "Delete?", 1000))
    assertFalse(names.isRepeated(8, "Delete?", 1500))
  }

  @Test
  fun namesWithoutAWindowOrTextAreNeverRepeated() {
    assertFalse(names.isRepeated(-1, "Menu", 1000))
    assertFalse(names.isRepeated(-1, "Menu", 1100))
    assertFalse(names.isRepeated(7, "", 1200))
    assertFalse(names.isRepeated(7, null, 1300))
    assertFalse(names.isRepeated(7, "Menu", 1400))
  }
}
