package com.northfield.loreturn.data.local

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import java.io.File

/**
 * Local voice-note audio recorder & player storing M4A clips inside filesDir/voice_notes.
 */
class VoiceNoteRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var currentPath: String? = null
    private var startMs: Long = 0L

    fun startRecording(entryId: String): Result<String> = runCatching {
        stopRecording()
        val dir = File(context.filesDir, "voice_notes").apply { mkdirs() }
        val outFile = File(dir, "${entryId}_${System.currentTimeMillis()}.m4a")
        val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        try {
            rec.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(96_000)
                setAudioSamplingRate(44_100)
                setOutputFile(outFile.absolutePath)
                prepare()
                start()
            }
            recorder = rec
        } finally {
            if (recorder !== rec) {
                runCatching { rec.release() }
            }
        }
        currentPath = outFile.absolutePath
        startMs = System.currentTimeMillis()
        outFile.absolutePath
    }

    fun stopRecording(): Pair<String?, Int> {
        val path = currentPath
        val durationSec = if (startMs > 0L) {
            ((System.currentTimeMillis() - startMs) / 1000L).toInt().coerceAtLeast(1)
        } else {
            0
        }
        runCatching {
            recorder?.stop()
        }
        runCatching {
            recorder?.release()
        }
        recorder = null
        currentPath = null
        startMs = 0L
        return path to durationSec
    }

    fun playClip(path: String, onCompletion: () -> Unit): Result<Unit> = runCatching {
        stopPlayback()
        val file = File(path)
        require(file.exists() && file.length() > 0L) { "Voice clip unavailable" }
        player = MediaPlayer().apply {
            setDataSource(file.absolutePath)
            setOnCompletionListener {
                stopPlayback()
                onCompletion()
            }
            prepare()
            start()
        }
    }

    fun stopPlayback() {
        runCatching {
            player?.stop()
        }
        runCatching {
            player?.release()
        }
        player = null
    }

    fun releaseAll() {
        stopRecording()
        stopPlayback()
    }
}
