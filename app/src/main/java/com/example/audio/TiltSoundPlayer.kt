package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.provider.OpenableColumns
import java.io.File

class TiltSoundPlayer(private val context: Context) {

    private var alertPlayer: MediaPlayer? = null
    private var previewPlayer: MediaPlayer? = null
    private var isAlertPlaying = false
    @Volatile
    private var currentVolumePercent: Int = DEFAULT_VOLUME_PERCENT

    private val alarmAudioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ALARM)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()

    @Synchronized
    fun setVolumePercent(percent: Int) {
        val clamped = clampVolumePercent(percent)
        currentVolumePercent = clamped
        val volume = computeMediaPlayerVolume(clamped)
        if (isAlertPlaying) {
            try {
                alertPlayer?.setVolume(volume, volume)
            } catch (_: Exception) {}
        }
        try {
            previewPlayer?.setVolume(volume, volume)
        } catch (_: Exception) {}
    }

    fun getCustomAudioFile(): File = File(context.filesDir, CUSTOM_AUDIO_FILENAME)

    fun hasCustomAudioFile(): Boolean {
        val file = getCustomAudioFile()
        return file.exists() && file.length() > 0L
    }

    /**
     * Copies and validates a user-chosen audio file from SAF [uri] into app-private storage
     * so playback works reliably offline and across reboots without storage permissions.
     */
    fun importCustomAudioFromUri(uri: Uri): Result<String> {
        val tempFile = File(context.filesDir, "$CUSTOM_AUDIO_FILENAME.tmp")
        return try {
            val displayName = resolveDisplayName(uri)
            val input = context.contentResolver.openInputStream(uri)
                ?: return Result.failure(IllegalStateException("無法開啟選擇的檔案"))

            input.use { stream ->
                tempFile.outputStream().use { out ->
                    val buffer = ByteArray(16 * 1024)
                    var totalBytes = 0L
                    while (true) {
                        val read = stream.read(buffer)
                        if (read < 0) break
                        totalBytes += read
                        if (totalBytes > MAX_CUSTOM_AUDIO_BYTES) {
                            throw IllegalArgumentException("音檔大小超過上限 (30MB)")
                        }
                        out.write(buffer, 0, read)
                    }
                    if (totalBytes <= 0L) {
                        throw IllegalArgumentException("音檔內容為空")
                    }
                }
            }

            // Validate that Android MediaPlayer can actually decode this audio file
            val validator = MediaPlayer()
            try {
                validator.setDataSource(tempFile.absolutePath)
                validator.prepare()
            } finally {
                try {
                    validator.release()
                } catch (_: Exception) {}
            }

            val dest = getCustomAudioFile()
            if (dest.exists()) {
                dest.delete()
            }
            if (!tempFile.renameTo(dest)) {
                tempFile.copyTo(dest, overwrite = true)
                tempFile.delete()
            }
            Result.success(displayName)
        } catch (e: Exception) {
            if (tempFile.exists()) {
                tempFile.delete()
            }
            Result.failure(e)
        }
    }

    private fun resolveDisplayName(uri: Uri): String {
        try {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        } catch (_: Exception) {}
        return uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() } ?: "自訂音檔"
    }

    /**
     * Start playing the chosen sound effect repeatedly at app-local volume scaling
     * without modifying the device's system alarm stream volume.
     */
    @Synchronized
    fun startAlert(soundType: SoundEffectType, volumePercent: Int = currentVolumePercent) {
        if (isAlertPlaying) return
        stopPreview()

        val clamped = clampVolumePercent(volumePercent)
        currentVolumePercent = clamped
        val volume = computeMediaPlayerVolume(clamped)

        try {
            val player = createMediaPlayer(soundType, looping = true, volume = volume)
            if (player != null) {
                alertPlayer?.release()
                alertPlayer = player
                player.start()
                isAlertPlaying = true
            }
        } catch (_: Exception) {
            isAlertPlaying = false
        }
    }

    /**
     * Stop alert sound immediately.
     */
    @Synchronized
    fun stopAlert() {
        if (!isAlertPlaying && alertPlayer == null) return
        isAlertPlaying = false
        try {
            alertPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                release()
            }
        } catch (_: Exception) {
            // Ignore
        } finally {
            alertPlayer = null
        }
    }

    /**
     * Play checkmark completion sound when countdown reaches 0, without altering system alarm volume.
     */
    @Synchronized
    fun playCheckmarkSound(volumePercent: Int = currentVolumePercent) {
        stopAlert()
        stopPreview()
        val clamped = clampVolumePercent(volumePercent)
        currentVolumePercent = clamped
        val volume = computeMediaPlayerVolume(clamped)

        try {
            val player = MediaPlayer()
            player.setAudioAttributes(alarmAudioAttributes)
            player.isLooping = false
            player.setVolume(volume, volume)

            val afd = context.resources.openRawResourceFd(com.example.R.raw.sound_checkmark) ?: return
            try {
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            } finally {
                afd.close()
            }
            player.prepare()
            player.setOnCompletionListener { mp ->
                try {
                    mp.release()
                } catch (_: Exception) {}
            }
            player.start()
        } catch (_: Exception) {
            // Ignore
        }
    }

    /**
     * Play the sound once for preview in settings at app-local volume scaling
     * without changing system alarm clock volume.
     */
    @Synchronized
    fun previewSound(soundType: SoundEffectType, volumePercent: Int = currentVolumePercent) {
        stopPreview()
        val clamped = clampVolumePercent(volumePercent)
        currentVolumePercent = clamped
        val volume = computeMediaPlayerVolume(clamped)

        try {
            val player = createMediaPlayer(soundType, looping = false, volume = volume)
            if (player != null) {
                previewPlayer = player
                player.setOnCompletionListener { mp ->
                    try {
                        mp.release()
                    } catch (_: Exception) {}
                    if (previewPlayer == mp) {
                        previewPlayer = null
                    }
                }
                player.start()
            }
        } catch (_: Exception) {
            stopPreview()
        }
    }

    @Synchronized
    fun stopPreview() {
        try {
            previewPlayer?.apply {
                if (isPlaying) {
                    stop()
                }
                release()
            }
        } catch (_: Exception) {
            // Ignore
        } finally {
            previewPlayer = null
        }
    }

    @Synchronized
    fun releaseAll() {
        stopAlert()
        stopPreview()
    }

    private fun createMediaPlayer(
        soundType: SoundEffectType,
        looping: Boolean,
        volume: Float
    ): MediaPlayer? {
        val player = MediaPlayer()
        player.setAudioAttributes(alarmAudioAttributes)
        player.isLooping = looping
        player.setVolume(volume, volume)

        when {
            soundType == SoundEffectType.CUSTOM && hasCustomAudioFile() -> {
                player.setDataSource(getCustomAudioFile().absolutePath)
            }
            soundType.rawResId != null -> {
                val afd = context.resources.openRawResourceFd(soundType.rawResId) ?: return null
                try {
                    player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                } finally {
                    afd.close()
                }
            }
            else -> {
                val uri: Uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    ?: return null
                player.setDataSource(context, uri)
            }
        }

        player.prepare()
        return player
    }

    fun isPlayingAlert(): Boolean = isAlertPlaying

    companion object {
        const val MIN_VOLUME_PERCENT = 5
        const val MAX_VOLUME_PERCENT = 100
        const val DEFAULT_VOLUME_PERCENT = 60
        const val CUSTOM_AUDIO_FILENAME = "custom_alert_audio"
        const val MAX_CUSTOM_AUDIO_BYTES = 30L * 1024L * 1024L

        fun clampVolumePercent(percent: Int): Int {
            return percent.coerceIn(MIN_VOLUME_PERCENT, MAX_VOLUME_PERCENT)
        }

        fun computeMediaPlayerVolume(percent: Int): Float {
            val ratio = clampVolumePercent(percent) / 100f
            return (ratio * ratio).coerceIn(0.0025f, 1.0f)
        }
    }
}
