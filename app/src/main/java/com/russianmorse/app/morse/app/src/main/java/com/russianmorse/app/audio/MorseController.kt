
package com.russianmorse.app.audio

import android.os.Handler
import android.os.Looper
import com.russianmorse.app.morse.MorseTimingDecoder

class MorseController(
    private val onText: (String) -> Unit,
    private val onFrequency: (Int) -> Unit,
    private val onQuality: (Float) -> Unit,
    private val onStatus: (String) -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    private val decoder = MorseTimingDecoder()

    private val processor = SignalProcessor(
        onPulse = { pulse ->
            mainHandler.post {
                decoder.process(pulse)
                onText(decoder.getText())
            }
        },
        onFrequency = { frequency ->
            mainHandler.post {
                onFrequency(frequency)
            }
        },
        onQuality = { quality ->
            mainHandler.post {
                onQuality(quality)
            }
        }
    )

    private val receiver = AudioReceiver(
        onSamples = { samples, count, rate ->
            processor.process(samples, count, rate)
        },
        onError = { message ->
            mainHandler.post {
                onStatus(message)
            }
        }
    )

    fun start() {
        decoder.reset()
        onText("")
        onStatus("Приём запущен")
        receiver.start()
    }

    fun stop() {
        receiver.stop()

        mainHandler.post {
            decoder.finish()
            onText(decoder.getText())
            onStatus("Приём остановлен")
        }
    }

    fun isRunning(): Boolean = receiver.isRunning()
}
