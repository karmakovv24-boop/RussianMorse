
package com.russianmorse.app.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlin.concurrent.thread

class AudioReceiver(
    private val onSamples: (ShortArray, Int, Int) -> Unit,
    private val onError: (String) -> Unit
) {
    private var recorder: AudioRecord? = null
    private var worker: Thread? = null

    @Volatile
    private var running = false

    fun start() {
        if (running) return

        worker = thread(name = "MorseAudioReceiver") {
            var audio: AudioRecord? = null

            try {
                val rate = 44100

                val minBuffer = AudioRecord.getMinBufferSize(
                    rate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )

                if (minBuffer <= 0) {
                    onError("Ошибка настройки микрофона")
                    return@thread
                }

                audio = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    rate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuffer * 2
                )

                if (audio.state != AudioRecord.STATE_INITIALIZED) {
                    onError("Микрофон не готов")
                    return@thread
                }

                recorder = audio
                audio.startRecording()
                running = true

                val buffer = ShortArray(1024)

                while (running) {
                    val count = audio.read(
                        buffer,
                        0,
                        buffer.size
                    )

                    if (count > 0) {
                        onSamples(
                            buffer.copyOf(count),
                            count,
                            rate
                        )
                    } else if (count < 0) {
                        onError("Ошибка чтения аудио: $count")
                        break
                    }
                }

            } catch (e: SecurityException) {
                onError("Нет разрешения на микрофон")
            } catch (e: Exception) {
                onError("Ошибка аудио: ${e.message}")
            } finally {
                running = false

                try {
                    if (audio?.recordingState ==
                        AudioRecord.RECORDSTATE_RECORDING
                    ) {
                        audio.stop()
                    }
                } catch (_: Exception) {
                }

                audio?.release()
                recorder = null
            }
        }
    }

    fun stop() {
        running = false
    }

    fun isRunning() = running
}
