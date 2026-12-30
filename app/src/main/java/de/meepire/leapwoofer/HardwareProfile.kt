package de.meepire.leapwoofer

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * Small audio-routing helper. The old hardware detection (SoC tiers, thermal state,
 * codec probes, Bluetooth codec inference) has been removed; fixed conservative limits are
 * used instead and the route is read straight from the connected audio devices.
 */
class HardwareProfile(private val context: Context) {

    enum class Route {
        SPEAKER, EARPIECE, WIRED, USB, BLUETOOTH, BLUETOOTH_LE, HDMI, LINE, OTHER
    }

    enum class CodecTier { UNKNOWN }

    companion object {
        /** Peak ceiling at the end of the chain, in dBFS. */
        const val LIMITER_CEILING_DB = -1f

        /** Hard cap when no true-peak limiter is in the chain (API < 28). */
        const val UNLIMITED_PATH_MAX_DB = 4f

        /** Fixed make-up gain budget per route, in dB. */
        fun gainCeilingDb(
            route: Route,
            limiterAvailable: Boolean,
            thermalScale: Float = 1f
        ): Float {
            val base = when (route) {
                Route.WIRED, Route.USB -> 12f
                Route.BLUETOOTH, Route.BLUETOOTH_LE -> 11f
                Route.SPEAKER -> 6f
                Route.EARPIECE -> 3f
                Route.HDMI, Route.LINE -> 7f
                Route.OTHER -> 5f
            }
            val limited = if (limiterAvailable) base else minOf(base, UNLIMITED_PATH_MAX_DB)
            return (limited * thermalScale.coerceIn(0f, 1f)).coerceAtLeast(0f)
        }

        fun airScaleFor(codec: CodecTier): Float = 1f

        /** Maps a framework [AudioDeviceInfo] type onto the route whose ceiling applies. */
        fun routeForDeviceType(type: Int): Route = when (type) {
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
            AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE -> Route.SPEAKER

            AudioDeviceInfo.TYPE_BUILTIN_EARPIECE -> Route.EARPIECE

            AudioDeviceInfo.TYPE_WIRED_HEADPHONES,
            AudioDeviceInfo.TYPE_WIRED_HEADSET -> Route.WIRED

            AudioDeviceInfo.TYPE_USB_DEVICE,
            AudioDeviceInfo.TYPE_USB_HEADSET,
            AudioDeviceInfo.TYPE_USB_ACCESSORY -> Route.USB

            AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
            AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
            AudioDeviceInfo.TYPE_HEARING_AID -> Route.BLUETOOTH

            AudioDeviceInfo.TYPE_BLE_HEADSET,
            AudioDeviceInfo.TYPE_BLE_SPEAKER,
            AudioDeviceInfo.TYPE_BLE_BROADCAST -> Route.BLUETOOTH_LE

            AudioDeviceInfo.TYPE_HDMI,
            AudioDeviceInfo.TYPE_HDMI_ARC,
            AudioDeviceInfo.TYPE_HDMI_EARC -> Route.HDMI

            AudioDeviceInfo.TYPE_LINE_ANALOG,
            AudioDeviceInfo.TYPE_LINE_DIGITAL,
            AudioDeviceInfo.TYPE_AUX_LINE,
            AudioDeviceInfo.TYPE_DOCK -> Route.LINE

            else -> Route.OTHER
        }
    }

    private val audioManager: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    /** How far the media volume is below its maximum on an output of [deviceType], in dB. */
    @SuppressLint("WrongConstant")
    fun mediaAttenuationDb(deviceType: Int): Float {
        val stream = AudioManager.STREAM_MUSIC
        val index = audioManager.getStreamVolume(stream)
        val max = audioManager.getStreamMaxVolume(stream)
        if (max <= 0) return 0f
        val drop = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            audioManager.getStreamVolumeDb(stream, max, deviceType) -
                audioManager.getStreamVolumeDb(stream, index, deviceType)
        } else {
            50f * (1 - index.toFloat() / max)
        }
        return if (drop.isFinite()) drop.coerceIn(0f, 60f) else 60f
    }

    private var volumeReceiver: BroadcastReceiver? = null

    /** [onChanged] fires on the main thread each time the media volume moves a step. */
    fun startVolumeMonitoring(onChanged: () -> Unit) {
        if (volumeReceiver != null) return
        var last = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                val now = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                if (now == last) return
                last = now
                onChanged()
            }
        }
        ContextCompat.registerReceiver(
            context, receiver, IntentFilter("android.media.VOLUME_CHANGED_ACTION"),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        volumeReceiver = receiver
    }

    fun stopVolumeMonitoring() {
        volumeReceiver?.let { context.unregisterReceiver(it) }
        volumeReceiver = null
    }

    /** The device the media mix is actually being played on. */
    fun activeOutputDevice(): AudioDeviceInfo? {
        val outputs = audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        if (outputs.isEmpty()) return null
        return outputs
            .filter { routingPriority(it) > 0 }
            .maxByOrNull { routingPriority(it) }
            ?: outputs.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
            ?: outputs.first()
    }

    private fun routingPriority(device: AudioDeviceInfo): Int = when (device.type) {
        AudioDeviceInfo.TYPE_USB_HEADSET,
        AudioDeviceInfo.TYPE_USB_DEVICE,
        AudioDeviceInfo.TYPE_USB_ACCESSORY -> 70

        AudioDeviceInfo.TYPE_WIRED_HEADSET,
        AudioDeviceInfo.TYPE_WIRED_HEADPHONES -> 60

        AudioDeviceInfo.TYPE_BLE_HEADSET,
        AudioDeviceInfo.TYPE_BLE_SPEAKER,
        AudioDeviceInfo.TYPE_BLE_BROADCAST,
        AudioDeviceInfo.TYPE_BLUETOOTH_A2DP -> 50

        AudioDeviceInfo.TYPE_HEARING_AID -> 40

        AudioDeviceInfo.TYPE_HDMI,
        AudioDeviceInfo.TYPE_HDMI_ARC,
        AudioDeviceInfo.TYPE_HDMI_EARC -> 30

        AudioDeviceInfo.TYPE_LINE_ANALOG,
        AudioDeviceInfo.TYPE_LINE_DIGITAL,
        AudioDeviceInfo.TYPE_AUX_LINE,
        AudioDeviceInfo.TYPE_DOCK -> 20

        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
        AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE -> 10

        else -> 0
    }
}
