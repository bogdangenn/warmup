package com.example.warmup.ui.effects

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import kotlin.math.*
import kotlin.random.Random

@Composable
private fun Anim(modifier: Modifier, block: DrawScope.(t: Float) -> Unit) {
    val t by rememberInfiniteTransition("eff").animateFloat(
        0f, 1f, infiniteRepeatable(tween(4000, easing = LinearEasing), RepeatMode.Restart)
    )
    Canvas(modifier) { block(t) }
}

private fun lerpC(a: Color, b: Color, t: Float): Color = Color(
    a.red + (b.red - a.red) * t,
    a.green + (b.green - a.green) * t,
    a.blue + (b.blue - a.blue) * t, 1f
)

object FireEffect : Effect {
    override val id = "fire"; override val title = "Огонь"
    @Composable override fun Render(modifier: Modifier, colorA: Color, colorB: Color, progress: Float) =
        Anim(modifier) { t ->
            for (i in 0 until 90) {
                val x = size.width * i / 90f
                val h = size.height * (0.25f + 0.35f * abs(sin(t * 6f + i * 0.3f)) * progress)
                drawCircle(lerpC(colorA, colorB, abs(sin(t * 3f + i * 0.5f))).copy(alpha = 0.55f),
                    size.width / 40f, Offset(x, size.height - h))
            }
        }
}

object PlasmaEffect : Effect {
    override val id = "plasma"; override val title = "Плазма"
    @Composable override fun Render(modifier: Modifier, colorA: Color, colorB: Color, progress: Float) =
        Anim(modifier) { t ->
            val step = 16f
            var y = 0f
            while (y < size.height) {
                var x = 0f
                while (x < size.width) {
                    val v = sin(x / 60f + t * 6f) + sin(y / 60f + t * 4f) + sin((x + y) / 80f + t * 5f)
                    drawRect(lerpC(colorA, colorB, ((v + 3f) / 6f).coerceIn(0f, 1f)).copy(alpha = 0.7f * progress),
                        Offset(x, y), Size(step, step))
                    x += step
                }
                y += step
            }
        }
}

object MatrixEffect : Effect {
    override val id = "matrix"; override val title = "Матрица"
    @Composable override fun Render(modifier: Modifier, colorA: Color, colorB: Color, progress: Float) {
        val rnd = remember { List(60) { Random.nextFloat() } }
        Anim(modifier) { t ->
            rnd.forEachIndexed { i, r ->
                drawRect(lerpC(colorA, colorB, r).copy(alpha = 0.8f * progress),
                    Offset(size.width * i / 60f, ((r + t) % 1f) * size.height), Size(6f, 40f))
            }
        }
    }
}

object AuroraEffect : Effect {
    override val id = "aurora"; override val title = "Аврора"
    @Composable override fun Render(modifier: Modifier, colorA: Color, colorB: Color, progress: Float) =
        Anim(modifier) { t ->
            for (k in 0..6) {
                val path = Path()
                path.moveTo(0f, size.height)
                var x = 0f
                while (x <= size.width) {
                    path.lineTo(x, size.height * (0.4f + 0.3f * sin(x / 120f + t * 4f + k * 0.7f)))
                    x += 20f
                }
                path.lineTo(size.width, size.height); path.close()
                drawPath(path, lerpC(colorA, colorB, k / 6f).copy(alpha = 0.25f * progress))
            }
        }
}

object LightningEffect : Effect {
    override
