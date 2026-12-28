package com.najmatyawmi.app

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class EgyptianTtsManager(context: Context, private val store: LocalStore) : TextToSpeech.OnInitListener {
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext, this)
    private var ready = false

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val res = tts?.setLanguage(Locale("ar", "EG"))
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts?.setLanguage(Locale("ar"))
            }
            ready = true
        }
    }

    fun speak(message: String) {
        if (!store.voiceEnabled || !ready || message.isBlank()) return
        tts?.setSpeechRate(store.speechRate)
        tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "najmat_${System.currentTimeMillis()}")
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
    }
}
