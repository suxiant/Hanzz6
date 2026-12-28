package com.example.data

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import java.util.Locale
import java.util.UUID

private const val TAG = "ChineseTtsManager"

class ChineseTtsManager(
    context: Context,
    private val onAvailabilityChanged: (Boolean) -> Unit,
    private val onSpeakingStateChanged: (Boolean) -> Unit
) : TextToSpeech.OnInitListener {

    private var tts: TextToSpeech? = null
    private var isInitialized = false
    private var isMandarinSupported = false
    private var currentSpeechRate = 1.0f

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize TextToSpeech", e)
            onAvailabilityChanged(false)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val engine = tts ?: return
            val result = engine.setLanguage(Locale.SIMPLIFIED_CHINESE)
            isMandarinSupported = result != TextToSpeech.LANG_MISSING_DATA &&
                result != TextToSpeech.LANG_NOT_SUPPORTED

            if (!isMandarinSupported) {
                // Try explicit zh-CN locale tag as secondary check
                val zhCnResult = engine.setLanguage(Locale.forLanguageTag("zh-CN"))
                isMandarinSupported = zhCnResult != TextToSpeech.LANG_MISSING_DATA &&
                    zhCnResult != TextToSpeech.LANG_NOT_SUPPORTED
            }

            engine.setSpeechRate(currentSpeechRate)
            engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    onSpeakingStateChanged(true)
                }

                override fun onDone(utteranceId: String?) {
                    onSpeakingStateChanged(false)
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    onSpeakingStateChanged(false)
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    onSpeakingStateChanged(false)
                }
            })

            isInitialized = true
            onAvailabilityChanged(isMandarinSupported)
            Log.d(TAG, "TTS initialized. Mandarin supported=$isMandarinSupported")
        } else {
            Log.w(TAG, "TTS init failed with status=$status")
            isInitialized = false
            onAvailabilityChanged(false)
        }
    }

    fun setSpeechRate(rate: Float) {
        currentSpeechRate = rate.coerceIn(0.8f, 1.5f)
        if (isInitialized) {
            tts?.setSpeechRate(currentSpeechRate)
        }
    }

    fun speak(text: String, onComplete: (() -> Unit)? = null) {
        val engine = tts
        if (!isInitialized || !isMandarinSupported || engine == null || text.isBlank()) {
            onComplete?.invoke()
            return
        }

        val utteranceId = UUID.randomUUID().toString()
        engine.setSpeechRate(currentSpeechRate)
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(id: String?) {
                if (id == utteranceId) onSpeakingStateChanged(true)
            }

            override fun onDone(id: String?) {
                if (id == utteranceId) {
                    onSpeakingStateChanged(false)
                    onComplete?.invoke()
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(id: String?) {
                if (id == utteranceId) {
                    onSpeakingStateChanged(false)
                    onComplete?.invoke()
                }
            }

            override fun onError(id: String?, errorCode: Int) {
                if (id == utteranceId) {
                    onSpeakingStateChanged(false)
                    onComplete?.invoke()
                }
            }
        })

        engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    fun stop() {
        tts?.stop()
        onSpeakingStateChanged(false)
    }

    fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (e: Exception) {
            Log.w(TAG, "Error shutting down TTS", e)
        } finally {
            tts = null
            isInitialized = false
        }
    }
}
