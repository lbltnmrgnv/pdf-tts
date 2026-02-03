package com.misha.pdftts.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.channels.Channel

class TtsPlayer(
  private val context: Context,
) {
  private var tts: TextToSpeech? = null

  private val events = Channel<Event>(capacity = Channel.BUFFERED)

  sealed class Event {
    data object Ready : Event()
    data object Done : Event()
    data class Error(val message: String) : Event()
  }

  suspend fun init(locale: Locale = Locale("ru", "RU")) {
    if (tts != null) return

    tts = TextToSpeech(context) { status ->
      if (status == TextToSpeech.SUCCESS) {
        val engine = tts ?: return@TextToSpeech
        engine.language = locale
        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
          override fun onStart(utteranceId: String?) {}
          override fun onDone(utteranceId: String?) {
            events.trySend(Event.Done)
          }

          @Deprecated("Deprecated in Java")
          override fun onError(utteranceId: String?) {
            events.trySend(Event.Error("TTS error"))
          }

          override fun onError(utteranceId: String?, errorCode: Int) {
            events.trySend(Event.Error("TTS error $errorCode"))
          }
        })
        events.trySend(Event.Ready)
      } else {
        events.trySend(Event.Error("TTS init failed"))
      }
    }
  }

  fun setRate(rate: Float) {
    tts?.setSpeechRate(rate)
  }

  fun speak(text: String) {
    val id = UUID.randomUUID().toString()
    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
  }

  fun stop() {
    tts?.stop()
  }

  fun shutdown() {
    tts?.stop()
    tts?.shutdown()
    tts = null
  }

  fun events(): Channel<Event> = events
}
