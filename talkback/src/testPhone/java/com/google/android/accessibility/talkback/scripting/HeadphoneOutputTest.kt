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

package com.google.android.accessibility.talkback.scripting

import android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_CAR_AUDIO
import android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_HEADPHONES
import android.bluetooth.BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER
import android.media.AudioDeviceInfo.TYPE_BLE_HEADSET
import android.media.AudioDeviceInfo.TYPE_BLE_SPEAKER
import android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP
import android.media.AudioDeviceInfo.TYPE_BUILTIN_EARPIECE
import android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER
import android.media.AudioDeviceInfo.TYPE_HEARING_AID
import android.media.AudioDeviceInfo.TYPE_USB_DEVICE
import android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES
import com.google.android.accessibility.talkback.scripting.HeadphoneOutput.isHeadphones
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Which outputs a script can trust to be heard only by the user. */
class HeadphoneOutputTest {
  @Test
  fun headphonesAndHearingAidsCount() {
    for (type in listOf(TYPE_WIRED_HEADPHONES, TYPE_BLE_HEADSET, TYPE_HEARING_AID)) {
      assertTrue("type $type", isHeadphones(type, null))
    }
  }

  @Test
  fun speakersDoNotCount() {
    for (type in
      listOf(TYPE_BUILTIN_SPEAKER, TYPE_BUILTIN_EARPIECE, TYPE_BLE_SPEAKER, TYPE_USB_DEVICE)) {
      assertFalse("type $type", isHeadphones(type, null))
    }
  }

  @Test
  fun bluetoothDevicesCountUnlessTheySayTheyAreASpeakerOrCar() {
    assertTrue(isHeadphones(TYPE_BLUETOOTH_A2DP, AUDIO_VIDEO_HEADPHONES))
    assertTrue(isHeadphones(TYPE_BLUETOOTH_A2DP, null))
    assertFalse(isHeadphones(TYPE_BLUETOOTH_A2DP, AUDIO_VIDEO_LOUDSPEAKER))
    assertFalse(isHeadphones(TYPE_BLUETOOTH_A2DP, AUDIO_VIDEO_CAR_AUDIO))
  }
}
