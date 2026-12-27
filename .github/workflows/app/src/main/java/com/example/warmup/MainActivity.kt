package com.example.warmup

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.warmup.data.SettingsStore
import com.example.warmup.service.StressService
import com.example.warmup.ui.SettingsScreen
import com.example.warmup.ui.effects.EffectRegistry

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = SettingsStore(applicationContext)

        setContent {
            val threads by store.threads.collectAsStateWithLifecycle(initialValue = 4)
            val tempLimit by store.tempLimit.collectAsStateWithLifecycle(initialValue = 55)
            val effectId by store.effect.collectAsStateWithLifecycle(initialValue = "fire")
            val primary by store.colorPrimary.collectAsStateWithLifecycle(initialValue = 0xFF00B4FF)
            val accent by store.colorAccent.collectAsStateWithLifecycle(initialValue = 0xFFFF6B00)
            val bg by store.colorBg.collectAsStateWithLifecycle(initialValue = 0xFF0E0E14)
            val sLow by store.sliderLow.collectAsStateWithLifecycle(initialValue = 0xFF2196F3)
            val sHigh by store.sliderHigh.collectAsStateWithLifecycle(initialValue = 0xFFF44336)
            val danger by store.colorDanger.collectAsStateWithLifecycle(initialValue = 0xFFFF1744)
            val thermal by StressService.thermal.collectAsStateWithLifecycle()
            val running by StressService.isRunning.collectAsStateWithLifecycle()

            var showSettings by remember { mutableStateOf(false) }
            var showDetails by remember { mutableStateOf(false) }

            Box(Modifier.fillMaxSize().background(Color(bg))) {
                if (showSettings) {
                    SettingsScreen(
                        store = store,
                        threads = threads, tempLimit = tempLimit, effectId = effectId,
                        primary = Color(primary), accent = Color(accent),
                        sliderLow = Color(sLow), sliderHigh = Color(sHigh), danger = Color(danger),
                        onClose = { showSettings = false }
                    )
                } else {
                    // Эффект снизу
                    if (running) {
                        val effect = EffectRegistry.byId(effectId)
                        effect.Render(
                            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.45f).align(Alignment.BottomCenter),
                            colorA = Color(primary), colorB = Color(accent), progress = 1f
                        )
                    }

                    // Большая кнопка по центру
                    Box(
                        Modifier
                            .size(220.dp)
                            .align(Alignment.Center)
                            .background(
                                if (running) Color(accent) else Color(primary),
                                CircleShape
                            )
                            .clickable {
                                val i = Intent(this@MainActivity, StressService::class.java)
                                if (running) i.action = StressService.ACTION_STOP
                                else {
                                    i.action = StressService.ACTION_START
                                    i.putExtra(StressService.EXTRA_THREADS, threads)
                                    i.putExtra(StressService.EXTRA_TEMP, tempLimit.toFloat())
                                }
                                startForegroundService(i)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (running) "СТОП" else "РАЗОГРЕВ",
                            color = Color.Black,
                            style = MaterialTheme.typography.headlineMedium
                        )
                    }

                    // Шестерёнка в левом нижнем углу
                    IconButton(
                        onClick = { showSettings = true },
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                    ) {
                        Icon(Icons.Filled.Settings, "Настройки", tint = Color(primary))
                    }

                    // Стрелка + детали внизу по центру
                    Column(
                        Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.KeyboardArrowDown, "Подробнее",
                            tint = Color.White.copy(alpha = 0.4f),
                            modifier = Modifier.size(36.dp).clickable { showDetails = !showDetails }
                        )
                        if (showDetails) {
                            Card(Modifier.padding(8.dp)) {
                                Column(Modifier.padding(16.dp)) {
                                    Text("CPU: %.1f°C".format(thermal.maxCpuTemp), color = Color(primary))
                                    Text("Батарея: %.1f°C".format(thermal.batteryTemp), color = Color(primary))
                                    Text("Заряд: ${thermal.batteryPercent}%", color = Color(primary))
                                    Text("Загрузка: %.0f%%".format(thermal.cpuLoad), color = Color(primary))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
