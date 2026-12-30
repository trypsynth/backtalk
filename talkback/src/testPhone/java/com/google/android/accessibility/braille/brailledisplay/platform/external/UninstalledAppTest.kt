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

package com.google.android.accessibility.braille.brailledisplay.platform.external

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Looper
import com.google.android.accessibility.braille.brailledisplay.platform.Controller
import java.lang.reflect.Proxy
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.Implementation
import org.robolectric.annotation.Implements
import org.robolectric.shadows.ShadowApplicationPackageManager

/** Lenovo's Android throws when asked about the permission of an app that was just uninstalled. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], shadows = [UninstalledAppTest.ThrowingPackageManager::class])
class UninstalledAppTest {
  private val context: Context = RuntimeEnvironment.getApplication()

  @Implements(className = "android.app.ApplicationPackageManager", isInAndroidSdk = false)
  class ThrowingPackageManager : ShadowApplicationPackageManager() {
    @Implementation
    override fun checkPermission(permName: String?, pkgName: String?): Int =
      if (pkgName == GONE) {
        throw NullPointerException("AndroidPackage.getPackageName() on a null object reference")
      } else {
        super.checkPermission(permName, pkgName)
      }
  }

  // Not an object, since this module can't see every type that the methods take.
  private val noController =
    Proxy.newProxyInstance(javaClass.classLoader, arrayOf(Controller::class.java)) { _, _, _ ->
      null
    } as Controller

  @Test
  fun anAppThatCannotBeCheckedDoesNotHoldThePermission() {
    assertFalse(ExternalDisplayApps.holdsPermission(context, GONE))
  }

  @Test
  fun uninstallingAnAppDoesNotCrash() {
    val displays = ExternalBrailleDisplays(context, noController)
    displays.start()
    context.sendBroadcast(
      Intent(Intent.ACTION_PACKAGE_REMOVED, Uri.parse("package:$GONE"))
    )
    shadowOf(Looper.getMainLooper()).idle()
    displays.stop()
  }

  private companion object {
    const val GONE = "com.example.gone"
  }
}
