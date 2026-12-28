package com.najmatyawmi.app

import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import java.io.File

class MediaEffectsHelper(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null
    private var activeRecordingPath: String? = null

    fun playSuccessChime() {
        try {
            val tg = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
            tg.startTone(ToneGenerator.TONE_PROP_ACK, 220)
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                try {
                    tg.release()
                } catch (_: Exception) {
                }
            }, 350)
        } catch (_: Exception) {
        }
    }

    fun startRecording(fileKey: String): String? {
        stopRecording()
        return try {
            val dir = File(context.filesDir, "voices").apply { if (!exists()) mkdirs() }
            val outFile = File(dir, "${fileKey}_${System.currentTimeMillis()}.m4a")
            activeRecordingPath = outFile.absolutePath

            val mr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            mr.setAudioSource(MediaRecorder.AudioSource.MIC)
            mr.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            mr.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            mr.setOutputFile(outFile.absolutePath)
            mr.prepare()
            mr.start()
            recorder = mr
            activeRecordingPath
        } catch (_: Exception) {
            activeRecordingPath = null
            null
        }
    }

    fun stopRecording(): String? {
        val path = activeRecordingPath
        try {
            recorder?.stop()
        } catch (_: Exception) {
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        activeRecordingPath = null
        return path
    }

    fun playAudioPath(path: String): Boolean {
        stopPlayback()
        return try {
            val file = File(path)
            if (!file.exists()) return false
            val mp = MediaPlayer().apply {
                setDataSource(path)
                setOnCompletionListener { stopPlayback() }
                prepare()
                start()
            }
            player = mp
            true
        } catch (_: Exception) {
            false
        }
    }

    fun playAudioUri(uri: Uri): Boolean {
        stopPlayback()
        return try {
            val mp = MediaPlayer().apply {
                setDataSource(context, uri)
                setOnCompletionListener { stopPlayback() }
                prepare()
                start()
            }
            player = mp
            true
        } catch (_: Exception) {
            false
        }
    }

    fun stopPlayback() {
        try {
            player?.stop()
        } catch (_: Exception) {
        }
        try {
            player?.release()
        } catch (_: Exception) {
        }
        player = null
    }

    fun release() {
        stopRecording()
        stopPlayback()
    }
}
