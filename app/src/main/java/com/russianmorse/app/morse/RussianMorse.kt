
package com.russianmorse.app.morse

object RussianMorse {

    val alphabet = mapOf(
        "А" to ".-",
        "Б" to "-...",
        "В" to ".--",
        "Г" to "--.",
        "Д" to "-..",
        "Е" to ".",
        "Ж" to "...-",
        "З" to "--..",
        "И" to "..",
        "Й" to ".---",
        "К" to "-.-",
        "Л" to ".-..",
        "М" to "--",
        "Н" to "-.",
        "О" to "---",
        "П" to ".--.",
        "Р" to ".-.",
        "С" to "...",
        "Т" to "-",
        "У" to "..-",
        "Ф" to "..-.",
        "Х" to "....",
        "Ц" to "-.-.",
        "Ч" to "---.",
        "Ш" to "----",
        "Щ" to "--.-",
        "Ъ" to "--.--",
        "Ы" to "-.--",
        "Ь" to "-..-",
        "Э" to "..-..",
        "Ю" to "..--",
        "Я" to ".-.-."
    )

    val digits = mapOf(
        "0" to "-----",
        "1" to ".----",
        "2" to "..---",
        "3" to "...--",
        "4" to "....-",
        "5" to ".....",
        "6" to "-....",
        "7" to "--...",
        "8" to "---..",
        "9" to "----."
    )

    val all = alphabet + digits

    private val reverse = all.entries.associate {
        it.value to it.key
    }

    fun decode(code: String): String {
        return code.trim()
            .split(Regex("\\s{3,}"))
            .joinToString(" ") { word ->
                word.split(" ")
                    .filter { it.isNotBlank() }
                    .joinToString("") {
                        reverse[it] ?: "�"
                    }
            }
    }
}
