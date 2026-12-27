package com.example.warmup.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.warmup.data.SettingsStore
import com.example.warmup.ui.effects.EffectRegistry
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    store: SettingsStore,
    threads: Int, tempLimit: Int, effectId: String,
    primary: Color, accent: Color, sliderLow: Color, sliderHigh: Color, danger: Color,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var curThreads by remember(threads) { mutableStateOf(threads) }
    var curTemp by remember(tempLimit) { mutableStateOf(tempLimit) }
    var curEffect by remember(effectId) { mutableStateOf(effectId) }
    var tab by remember { mutableStateOf(0) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onClose) { Text("← Назад", color = primary) }
            Text("Настройки", style = MaterialTheme.typography.titleLarge, color = primary)
        }

        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Разгон", color = primary) })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Кастомизация", color = primary) })
        }

        when (tab) {
            0 -> Column(Modifier.padding(top = 16.dp)) {
                Text("Потоки: $curThreads", color = primary)
                Slider(
                    value = curThreads.toFloat(), valueRange = 1f..32f, steps = 30,
                    onValueChange = { curThreads = it.toInt() },
                    onValueChangeFinished = { scope.launch { store.setThreads(curThreads) } }
                )
                Spacer(Modifier.height(24.dp))

                val dangerLimit = 60
                Text(
                    "Лимит: $curTemp°C" + if (curTemp > dangerLimit) " ⚠" else "",
                    color = if (curTemp > dangerLimit) danger else primary
                )
                Slider(
                    value = curTemp.toFloat(), valueRange = 35f..85f, steps = 49,
                    colors = SliderDefaults.colors(
                        thumbColor = if (curTemp > dangerLimit) danger
                        else lerp(sliderLow, sliderHigh, (curTemp - 35) / 50f),
                        activeTrackColor = if (curTemp > dangerLimit) danger
                        else lerp(sliderLow, sliderHigh, (curTemp - 35) / 50f)
                    ),
                    onValueChange = { curTemp = it.toInt() },
                    onValueChangeFinished = { scope.launch { store.setTempLimit(curTemp) } }
                )
                Text("35..60 — ок, 60..75 — риск, 75+ — экстрим",
                    style = MaterialTheme.typography.bodySmall, color = primary.copy(alpha = 0.6f))
            }
            1 -> Column(Modifier.padding(top = 16.dp)) {
                Text("Эффект", color = primary)
                LazyColumn(Modifier.height(200.dp)) {
                    items(EffectRegistry.all.size) { i ->
                        val e = EffectRegistry.all[i]
                        Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = curEffect == e.id,
                                onClick = { curEffect = e.id; scope.launch { store.setEffect(e.id) } })
                            Text(e.title, color = primary)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Цвета", color = primary)
                ColorPicker("Основной", primary) { scope.launch { store.setPrimary(it) } }
                ColorPicker("Акцент", accent) { scope.launch { store.setAccent(it) } }
                ColorPicker("Фон", Color.Black) { scope.launch { store.setBg(it) } }
                ColorPicker("Ползунок-низ", sliderLow) { scope.launch { store.setSliderLow(it) } }
                ColorPicker("Ползунок-верх", sliderHigh) { scope.launch { store.setSliderHigh(it) } }
                ColorPicker("Опасность", danger) { scope.launch { store.setDanger(it) } }
            }
        }
    }
}

@Composable
private fun ColorPicker(label: String, current: Color, onPick: (Long) -> Unit) {
    val presets = listOf(
        0xFF00B4FF, 0xFFFF6B00, 0xFFFF1744, 0xFF00E676,
        0xFFFFEB3B, 0xFFAA00FF, 0xFF00BCD4, 0xFFFFFFFF
    )
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("$label", color = current, modifier = Modifier.width(120.dp))
        presets.forEach { p ->
            Box(Modifier.size(26.dp).padding(2.dp)
                .background(Color(p), CircleShape)
                .clickable { onPick(p) })
        }
    }
}

fun lerp(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = 1f
)
