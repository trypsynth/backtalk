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

import android.content.pm.PackageInstaller
import com.google.android.accessibility.talkback.R
import org.junit.Assert.assertEquals
import org.junit.Test

class InstallFailureTest {
  @Test
  fun eachKnownFailureHasItsOwnMessage() {
    assertEquals(
      R.string.update_install_blocked,
      InstallFailure.message(PackageInstaller.STATUS_FAILURE_BLOCKED),
    )
    assertEquals(
      R.string.update_install_conflict,
      InstallFailure.message(PackageInstaller.STATUS_FAILURE_CONFLICT),
    )
    assertEquals(
      R.string.update_install_no_storage,
      InstallFailure.message(PackageInstaller.STATUS_FAILURE_STORAGE),
    )
    assertEquals(
      R.string.update_install_incompatible,
      InstallFailure.message(PackageInstaller.STATUS_FAILURE_INCOMPATIBLE),
    )
  }

  @Test
  fun otherFailuresGetTheGeneralMessage() {
    assertEquals(
      R.string.update_install_failed,
      InstallFailure.message(PackageInstaller.STATUS_FAILURE),
    )
    assertEquals(
      R.string.update_install_failed,
      InstallFailure.message(PackageInstaller.STATUS_FAILURE_INVALID),
    )
  }
}
