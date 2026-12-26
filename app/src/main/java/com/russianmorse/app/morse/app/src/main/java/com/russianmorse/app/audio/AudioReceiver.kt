
package com.russianmorse.app.audio

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlin.concurrent.thread
import kotlin.math.sqrt

class AudioReceiver(
    private val onLevelChanged: (Float) -> Unit,
    private val onError: (String) -> Unit
) {

    private var recorder: AudioRecord? = null
    private var worker: Thread? = null

    @Volatile
    private var running = false

    fun start() {
        if (running) return

        worker = thread(name = "MorseAudioReceiver") {
            try {
                val sampleRate = 44100
                val minBuffer = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )

                if (minBuffer <= 0) {
                    onError("Не удалось настроить микрофон")
                    return@thread
                }

                val audio = AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuffer * 2
                )

                if (audio.state != AudioRecord.STATE_INITIALIZED) {
                    audio.release()
                    onError("Микрофон не инициализирован")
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
                        var sum = 0.0

                        for (i in 0 until count) {
                            val value = buffer[i] / 32768.0
                            sum += value * value
                        }

                        val rms = sqrt(sum / count).toFloat()
                        onLevelChanged(rms)
                    }
                }

                audio.stop()
                audio.release()

            } catch (e: SecurityException) {
                onError("Нет разрешения на микрофон")
            } catch (e: Exception) {
                onError("Ошибка приёма: ${e.message}")
            } finally {
                running = false
                recorder = null
            }
        }
    }

    fun stop() {
        running = false
        recorder?.let {
            try {
                it.stop()
            } catch (_: Exception) {
            }
        }
    }

    fun isRunning(): Boolean = running
}
