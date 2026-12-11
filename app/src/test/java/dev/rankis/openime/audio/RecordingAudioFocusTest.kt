package dev.rankis.openime.audio

import android.media.AudioDeviceInfo
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecordingAudioFocusTest {
    @Test
    fun keepsPlaybackOnClassicAndLowEnergyBluetoothSpeakers() {
        assertTrue(isBluetoothOutput(AudioDeviceInfo.TYPE_BLUETOOTH_A2DP))
        assertTrue(isBluetoothOutput(AudioDeviceInfo.TYPE_BLE_SPEAKER))
        assertTrue(isBluetoothOutput(AudioDeviceInfo.TYPE_BLE_BROADCAST))
    }

    @Test
    fun requestsFocusOnPhoneAndWiredOutputs() {
        assertFalse(isBluetoothOutput(AudioDeviceInfo.TYPE_BUILTIN_SPEAKER))
        assertFalse(isBluetoothOutput(AudioDeviceInfo.TYPE_WIRED_HEADPHONES))
        assertFalse(isBluetoothOutput(AudioDeviceInfo.TYPE_USB_HEADSET))
    }
}
