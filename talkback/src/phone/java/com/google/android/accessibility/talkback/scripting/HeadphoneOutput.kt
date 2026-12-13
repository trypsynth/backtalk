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

import android.Manifest
import android.bluetooth.BluetoothClass
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.annotation.VisibleForTesting
import androidx.core.content.ContextCompat
import com.google.android.accessibility.talkback.R
import com.google.android.accessibility.utils.SharedPreferencesUtils
import com.google.android.accessibility.utils.output.FeedbackController

/**
 * Whether only the user hears Backtalk: its speech plays on headphones or hearing aids. Scripts use
 * this to keep private text off a speaker, so when in doubt about where speech goes, the answer is
 * no. Bluetooth speakers and cars are the exception: they can only be told from headphones with the
 * permission for nearby devices, and without it they count as headphones.
 */
object HeadphoneOutput {
  fun isInUse(context: Context): Boolean {
    val audioManager = context.getSystemService(AudioManager::class.java) ?: return false
    val outputs = FeedbackController.possibleOutputs(audioManager)
    val isHeadphones = { device: AudioDeviceInfo ->
      isHeadphones(device.type, bluetoothClass(context, device))
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      // Speech can play on more than one output at once.
      return outputs.isNotEmpty() && outputs.all(isHeadphones)
    }
    // The outputs are everything that's connected, even if Backtalk is set to the phone's speaker.
    return !isSetToPhoneSpeaker(context) && outputs.any(isHeadphones)
  }

  private fun isSetToPhoneSpeaker(context: Context): Boolean =
    SharedPreferencesUtils.getSharedPreferences(context)
      .getString(context.getString(R.string.pref_audio_output_device_key), null) == "speaker"

  /** Returns what kind of Bluetooth device this is, or null if Backtalk can't tell. */
  private fun bluetoothClass(context: Context, device: AudioDeviceInfo): Int? {
    if (
      device.type != AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
        Build.VERSION.SDK_INT < Build.VERSION_CODES.P ||
        (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
          ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) !=
            PackageManager.PERMISSION_GRANTED)
    ) {
      return null
    }
    return try {
      context
        .getSystemService(BluetoothManager::class.java)
        ?.adapter
        ?.getRemoteDevice(device.address)
        ?.bluetoothClass
        ?.deviceClass
    } catch (e: IllegalArgumentException) {
      // Android hid the address.
      null
    } catch (e: SecurityException) {
      null
    }
  }

  @VisibleForTesting
  fun isHeadphones(type: Int, bluetoothClass: Int?): Boolean =
    when (type) {
      AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
      AudioDeviceInfo.TYPE_WIRED_HEADSET,
      AudioDeviceInfo.TYPE_USB_HEADSET,
      AudioDeviceInfo.TYPE_HEARING_AID,
      AudioDeviceInfo.TYPE_BLE_HEADSET -> true
      AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ->
        when (bluetoothClass) {
          BluetoothClass.Device.AUDIO_VIDEO_LOUDSPEAKER,
          BluetoothClass.Device.AUDIO_VIDEO_PORTABLE_AUDIO,
          BluetoothClass.Device.AUDIO_VIDEO_CAR_AUDIO,
          BluetoothClass.Device.AUDIO_VIDEO_HIFI_AUDIO,
          BluetoothClass.Device.AUDIO_VIDEO_SET_TOP_BOX,
          BluetoothClass.Device.AUDIO_VIDEO_VIDEO_DISPLAY_AND_LOUDSPEAKER -> false
          else -> true
        }
      else -> false
    }
}
