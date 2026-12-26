
package com.russianmorse.app.audio

import com.russianmorse.app.morse.MorsePulse
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sqrt

class SignalProcessor(
    private val onPulse: (MorsePulse) -> Unit,
    private val onFrequency: (Int) -> Unit,
    private val onQuality: (Float) -> Unit
) {
    private var noiseFloor = 0.0005
    private var active = false
    private var lastChange = System.nanoTime()

    private var detectedFrequency = 0

    private val minFrequency = 350
    private val maxFrequency = 1200
    private val frequencyStep = 50

    private var lastAnalysis = System.nanoTime()

    fun process(
        samples: ShortArray,
        count: Int,
        sampleRate: Int
    ) {
        if (count < 256) return

        var totalEnergy = 0.0

        for (i in 0 until count) {
            val value = samples[i] / 32768.0
            totalEnergy += value * value
        }

        val rms = sqrt(totalEnergy / count)

        // Поиск наиболее выраженного тонального сигнала
        var bestPower = 0.0
        var bestFrequency = 0

        for (frequency in minFrequency..maxFrequency step frequencyStep) {
            val power = goertzel(
                samples,
                count,
                sampleRate,
                frequency
            )

            if (power > bestPower) {
                bestPower = power
                bestFrequency = frequency
            }
        }

        val now = System.nanoTime()
        val elapsed = (now - lastAnalysis) / 1_000_000

        if (elapsed < 20) return
        lastAnalysis = now

        val signalPower = bestPower / (count * count)

        // Адаптивная оценка фонового уровня
        val threshold = maxOf(
            0.000003,
            noiseFloor * 3.0
        )

        val isSignal = signalPower > threshold &&
                rms > 0.002

        if (!active) {
            noiseFloor =
                noiseFloor * 0.98 + signalPower * 0.02
        }

        if (isSignal) {
            if (bestFrequency > 0) {
                detectedFrequency = bestFrequency
                onFrequency(bestFrequency)
            }
        }

        // Оценка качества тонального сигнала
        val quality = if (bestPower > 0 && totalEnergy > 0) {
            (signalPower / maxOf(rms * rms, 0.000001))
                .toFloat()
                .coerceIn(0f, 1f)
        } else {
            0f
        }

        onQuality(quality)

        // Определение начала и конца импульса
        if (isSignal != active) {
            val duration =
                (now - lastChange) / 1_000_000

            if (duration >= 25) {
                onPulse(
                    MorsePulse(
                        isSignal = active,
                        durationMs = duration
                    )
                )
            }

            active = isSignal
            lastChange = now
        }
    }

    private fun goertzel(
        samples: ShortArray,
        count: Int,
        sampleRate: Int,
        frequency: Int
    ): Double {
        val omega = 2.0 * PI * frequency / sampleRate
        val coefficient = 2.0 * cos(omega)

        var q0: Double
        var q1 = 0.0
        var q2 = 0.0

        for (i in 0 until count) {
            // Оконное сглаживание
            val window = 0.5 -
                0.5 * cos(2.0 * PI * i / (count - 1))

            val sample =
                samples[i] / 32768.0 * window

            q0 = sample + coefficient * q1 - q2
            q2 = q1
            q1 = q0
        }

        return q1 * q1 + q2 * q2 -
                coefficient * q1 * q2
    }

    fun finish() {
        val now = System.nanoTime()
        val duration = (now - lastChange) / 1_000_000

        if (duration >= 25) {
            onPulse(
                MorsePulse(
                    isSignal = active,
                    durationMs = duration
                )
            )
        }

        active = false
    }

    fun currentFrequency(): Int = detectedFrequency
}
