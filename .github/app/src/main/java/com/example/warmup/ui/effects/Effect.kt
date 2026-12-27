package com.example.warmup.ui.effects

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

interface Effect {
    val id: String
    val title: String
    @Composable fun Render(modifier: Modifier, colorA: Color, colorB: Color, progress: Float)
}

object EffectRegistry {
    val all: List<Effect> = listOf(
        FireEffect, PlasmaEffect, MatrixEffect, AuroraEffect,
        LightningEffect, LavaEffect, SmokeEffect, StarfieldEffect,
        WaveEffect, NeonPulseEffect, ElectricityEffect, BubblesEffect
    )
    fun byId(id: String) = all.firstOrNull { it.id == id } ?: FireEffect
}
