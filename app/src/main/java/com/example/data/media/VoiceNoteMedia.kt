package com.example.data.media

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File
import java.util.UUID

/**
 * Lightweight local voice recorder & player for Farag Chat voice notes.
 * Stores recordings strictly inside app-internal cache/files storage.
 */
class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L

    fun start(): File? {
        stopAndDiscard()
        return runCatching {
            val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
            val file = File(dir, "vn_${UUID.randomUUID().toString().take(8)}.m4a")
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioEncodingBitRate(64_000)
            r.setAudioSamplingRate(22_050)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            outputFile = file
            startTimeMs = System.currentTimeMillis()
            file
        }.onFailure {
            stopAndDiscard()
        }.getOrNull()
    }

    fun stopAndSave(): Pair<File, Int>? {
        val r = recorder ?: return null
        val file = outputFile ?: return null
        val elapsedSec = ((System.currentTimeMillis() - startTimeMs) / 1000L).toInt().coerceAtLeast(1)
        recorder = null
        outputFile = null
        return runCatching {
            r.stop()
            r.reset()
            r.release()
            if (file.exists() && file.length() > 0L) file to elapsedSec else null
        }.onFailure {
            runCatching { r.release() }
            runCatching { file.delete() }
        }.getOrNull()
    }

    fun stopAndDiscard() {
        val r = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        if (r != null) {
            runCatching { r.stop() }
            runCatching { r.reset() }
            runCatching { r.release() }
        }
        if (file != null && file.exists()) {
            runCatching { file.delete() }
        }
    }
}

class VoiceNotePlayer {
    private var player: MediaPlayer? = null

    fun play(
        path: String,
        speed: Float = 1f,
        onCompletion: () -> Unit,
    ): Boolean {
        stop()
        val file = File(path)
        if (!file.exists()) return false
        return runCatching {
            val mp = MediaPlayer()
            mp.setDataSource(file.absolutePath)
            mp.prepare()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                runCatching {
                    mp.playbackParams = mp.playbackParams.setSpeed(speed.coerceIn(0.5f, 2.0f))
                }
            }
            mp.setOnCompletionListener {
                stop()
                onCompletion()
            }
            mp.start()
            player = mp
            true
        }.onFailure {
            stop()
        }.getOrDefault(false)
    }

    fun getProgress(): Float {
        val mp = player ?: return 0f
        return runCatching {
            val duration = mp.duration.coerceAtLeast(1)
            (mp.currentPosition.toFloat() / duration).coerceIn(0f, 1f)
        }.getOrDefault(0f)
    }

    fun stop() {
        val mp = player
        player = null
        if (mp != null) {
            runCatching { if (mp.isPlaying) mp.stop() }
            runCatching { mp.release() }
        }
    }
}
