package dev.rankis.openime.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaRouter
import android.os.Build
import android.util.Log

interface RecordingFocus {
    fun request()
    fun abandon()
}

class RecordingAudioFocus(context: Context) : RecordingFocus {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val mediaRouter by lazy { context.getSystemService(MediaRouter::class.java) }
    private val mediaAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build()
    private val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build(),
        )
        .setOnAudioFocusChangeListener { }
        .build()

    private var focusGranted = false

    override fun request() {
        if (focusGranted || usesBluetoothMediaOutput()) {
            return
        }
        val result = audioManager.requestAudioFocus(focusRequest)
        focusGranted = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        if (!focusGranted) {
            Log.i(TAG, "Audio focus request denied; continuing recording")
        }
    }

    private fun usesBluetoothMediaOutput(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val outputs = audioManager.getAudioDevicesForAttributes(mediaAttributes)
            if (outputs.isNotEmpty()) return outputs.any { isBluetoothOutput(it.type) }
        }
        val route = mediaRouter.getSelectedRoute(MediaRouter.ROUTE_TYPE_LIVE_AUDIO)
        return route.deviceType == MediaRouter.RouteInfo.DEVICE_TYPE_BLUETOOTH
    }

    override fun abandon() {
        if (!focusGranted) {
            return
        }
        audioManager.abandonAudioFocusRequest(focusRequest)
        focusGranted = false
    }

    private companion object {
        const val TAG = "OpenVoiceIME"
    }
}

internal fun isBluetoothOutput(type: Int): Boolean = when (type) {
    AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
    AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
    AudioDeviceInfo.TYPE_BLE_HEADSET,
    AudioDeviceInfo.TYPE_BLE_SPEAKER,
    AudioDeviceInfo.TYPE_BLE_BROADCAST,
    AudioDeviceInfo.TYPE_HEARING_AID -> true
    else -> false
}
