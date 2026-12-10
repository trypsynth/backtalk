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
import androidx.annotation.StringRes
import com.google.android.accessibility.talkback.R

/** What to tell the user when Android doesn't install an update. */
object InstallFailure {
  /** Returns the message for a [PackageInstaller] failure [status], so the user knows why. */
  @JvmStatic
  @StringRes
  fun message(status: Int): Int =
    when (status) {
      // Play Protect, a device policy, or the maker's own protection refused the install.
      PackageInstaller.STATUS_FAILURE_BLOCKED -> R.string.update_install_blocked
      // The update can't replace the installed app, which for a newer build means that the two
      // are signed with different keys.
      PackageInstaller.STATUS_FAILURE_CONFLICT -> R.string.update_install_conflict
      PackageInstaller.STATUS_FAILURE_STORAGE -> R.string.update_install_no_storage
      PackageInstaller.STATUS_FAILURE_INCOMPATIBLE -> R.string.update_install_incompatible
      else -> R.string.update_install_failed
    }
}
