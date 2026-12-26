
package com.russianmorse.app.morse

data class MorsePulse(
    val isSignal: Boolean,
    val durationMs: Long
)

class MorseTimingDecoder {

    private var unitMs = 100.0
    private val currentCode = StringBuilder()
    private val output = StringBuilder()

    fun reset() {
        unitMs = 100.0
        currentCode.clear()
        output.clear()
    }

    fun process(pulse: MorsePulse) {
        val duration = pulse.durationMs.toDouble()

        if (pulse.isSignal) {
            val isDash = duration > unitMs * 2.0

            currentCode.append(
                if (isDash) "-" else "."
            )

            val measuredUnit = if (isDash) {
                duration / 3.0
            } else {
                duration
            }

            if (measuredUnit in 25.0..500.0) {
                unitMs = unitMs * 0.8 +
                    measuredUnit * 0.2
            }

        } else {
            when {
                duration >= unitMs * 5.0 -> {
                    finishLetter()
                    appendSpace()
                }

                duration >= unitMs * 2.0 -> {
                    finishLetter()
                }
            }
        }
    }

    private fun finishLetter() {
        if (currentCode.isEmpty()) return

        val code = currentCode.toString()

        val letter = RussianMorse.all.entries
            .firstOrNull { it.value == code }
            ?.key ?: "�"

        output.append(letter)
        currentCode.clear()
    }

    private fun appendSpace() {
        if (output.isNotEmpty() &&
            output.last() != ' '
        ) {
            output.append(' ')
        }
    }

    fun finish() {
        finishLetter()
    }

    fun getText(): String {
        return output.toString()
    }

    fun getSpeed(): Int {
        return (1200.0 / unitMs).toInt()
    }
}
