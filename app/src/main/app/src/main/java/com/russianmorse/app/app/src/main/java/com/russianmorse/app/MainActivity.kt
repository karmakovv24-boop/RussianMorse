
package com.russianmorse.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MorseApp() }
    }
}

@Composable
fun MorseApp() {
    var listening by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Ожидание приёма") }
    var text by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF62E6A5)
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF101827)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "📡 РУССКИЙ МОРЗЕ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF62E6A5)
                )

                Spacer(Modifier.height(20.dp))

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("СОСТОЯНИЕ ПРИЁМА")
                        Spacer(Modifier.height(12.dp))
                        Text(status)

                        Spacer(Modifier.height(15.dp))

                        Button(
                            onClick = {
                                listening = !listening
                                status = if (listening)
                                    "Приём включён"
                                else
                                    "Приём остановлен"
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (listening)
                                    "ОСТАНОВИТЬ"
                                else
                                    "НАЧАТЬ ПРИЁМ"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("РАСШИФРОВКА")
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text.ifEmpty {
                                "Здесь появится русский текст"
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                Spacer(Modifier.height(18.dp))

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("ИНСТРУМЕНТЫ")

                        Button(
                            onClick = {
                                status = "Архив будет добавлен"
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("📚 Архив сообщений")
                        }

                        Button(
                            onClick = {
                                status = "Настройки приёма"
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("⚙ Настройки")
                        }
                    }
                }
            }
        }
    }
}
