
package com.russianmorse.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.russianmorse.app.audio.MorseController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MorseApp() }
    }
}

@Composable
fun MorseApp() {
    var listening by remember { mutableStateOf(false) }
    var decodedText by remember { mutableStateOf("") }
    var frequency by remember { mutableIntStateOf(0) }
    var quality by remember { mutableFloatStateOf(0f) }
    var status by remember { mutableStateOf("Ожидание приёма") }

    val context = androidx.compose.ui.platform.LocalContext.current

    val controller = remember {
        MorseController(
            onText = { decodedText = it },
            onFrequency = { frequency = it },
            onQuality = { quality = it },
            onStatus = { status = it }
        )
    }

    val permissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { granted ->
            if (granted) {
                controller.start()
                listening = true
            } else {
                status = "Нет доступа к микрофону"
            }
        }

    DisposableEffect(controller) {
        onDispose {
            controller.stop()
        }
    }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF62E6A5),
            background = Color(0xFF101827),
            surface = Color(0xFF1D2A3D)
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
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "📡 РУССКИЙ МОРЗЕ",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFF62E6A5)
                )

                Text("Автономный радиотелеграфный помощник")

                Spacer(Modifier.height(24.dp))

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("СОСТОЯНИЕ ПРИЁМА")

                        Spacer(Modifier.height(10.dp))

                        Text(
                            status,
                            color = Color(0xFF62E6A5)
                        )

                        Spacer(Modifier.height(14.dp))

                        Button(
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                if (listening) {
                                    controller.stop()
                                    listening = false
                                } else {
                                    val granted =
                                        ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED

                                    if (granted) {
                                        controller.start()
                                        listening = true
                                    } else {
                                        permissionLauncher.launch(
                                            Manifest.permission.RECORD_AUDIO
                                        )
                                    }
                                }
                            }
                        ) {
                            Text(
                                if (listening)
                                    "ОСТАНОВИТЬ ПРИЁМ"
                                else
                                    "НАЧАТЬ ПРИЁМ"
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("АНАЛИЗ СИГНАЛА")

                        Spacer(Modifier.height(12.dp))

                        Text("Частота: $frequency Гц")
                        Text(
                            "Качество сигнала: " +
                                "${(quality * 100).toInt()}%"
                        )

                        LinearProgressIndicator(
                            progress = { quality },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(18.dp)) {
                        Text("РАСШИФРОВКА")

                        Spacer(Modifier.height(12.dp))

                        Text(
                            decodedText.ifEmpty {
                                "Здесь появится принятый текст"
                            },
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                OutlinedButton(
                    onClick = {
                        decodedText = ""
                        status = "Текст очищен"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Очистить текст")
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    "RUSSIAN MORSE • OFFLINE",
                    color = Color.Gray
                )
            }
        }
    }
}
