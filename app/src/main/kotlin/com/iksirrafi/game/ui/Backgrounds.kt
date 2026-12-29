package com.iksirrafi.game.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.iksirrafi.core.Theme
import kotlin.math.PI
import kotlin.math.sin

fun themeColors(theme: Theme): List<Color> = when (theme) {
    Theme.NIGHT -> listOf(Color(0xFF1B1446), Color(0xFF3A2A7C), Color(0xFF12506A))
    Theme.OCEAN -> listOf(Color(0xFF0B6E99), Color(0xFF07466E), Color(0xFF041E3D))
    Theme.SUNSET -> listOf(Color(0xFF3B1F5E), Color(0xFFB8436F), Color(0xFFE8854A))
    Theme.FOREST -> listOf(Color(0xFF0E3B43), Color(0xFF14533C), Color(0xFF0A2A20))
    Theme.SPACE -> listOf(Color(0xFF05030F), Color(0xFF160B33), Color(0xFF2A0F45))
}

private const val TAU = (2 * PI).toFloat()

/** 0..1 aralığında sözde rastgele ama sabit değer. */
private fun spread(i: Int, factor: Float) = (i * factor) % 1f

@Composable
fun AnimatedBackground(theme: Theme) {
    val transition = rememberInfiniteTransition(label = "background")
    val time by transition.animateFloat(
        0f, 1f, infiniteRepeatable(tween(30_000, easing = LinearEasing), RepeatMode.Restart), label = "time",
    )
    Canvas(Modifier.fillMaxSize()) {
        drawRect(Brush.verticalGradient(themeColors(theme)))
        when (theme) {
            Theme.NIGHT -> { stars(time, 40); bubbles(time, 16) }
            Theme.OCEAN -> { rays(time); fish(time); bubbles(time, 26) }
            Theme.SUNSET -> sunset(time)
            Theme.FOREST -> forest(time)
            Theme.SPACE -> space(time)
        }
    }
}

private fun DrawScope.stars(time: Float, count: Int) {
    repeat(count) { i ->
        val twinkle = 0.5f + 0.5f * sin(time * TAU * (6 + i % 5) + i)
        drawCircle(
            Color.White.copy(alpha = 0.15f + 0.55f * twinkle), (0.8f + i % 3 * 0.6f).dp.toPx(),
            Offset(size.width * spread(i, 0.618f), size.height * spread(i, 0.377f)),
        )
    }
}

private fun DrawScope.bubbles(time: Float, count: Int) {
    val colors = listOf(Color(0xFFFF6FC8), Color(0xFF35D6F2), Color(0xFFFFD21F), Color(0xFF8B7CFF))
    repeat(count) { i ->
        val phase = (time * (1 + i % 3) + i * 0.137f) % 1f
        val x = size.width * spread(i, 0.618f) + sin(phase * TAU * 2 + i) * 16.dp.toPx()
        val radius = (6 + (i * 7) % 24).dp.toPx()
        val y = size.height + radius - phase * (size.height + 2 * radius)
        drawCircle(colors[i % 4].copy(alpha = 0.10f), radius, Offset(x, y))
        drawCircle(Color.White.copy(alpha = 0.18f), radius * 0.18f, Offset(x - radius * 0.4f, y - radius * 0.4f))
    }
}

private fun DrawScope.rays(time: Float) {
    repeat(5) { i ->
        val x = size.width * (i / 4f) + sin(time * TAU * 2 + i) * 40.dp.toPx()
        val path = Path().apply {
            moveTo(x - 15.dp.toPx(), 0f)
            lineTo(x + 25.dp.toPx(), 0f)
            lineTo(x + 130.dp.toPx(), size.height * 0.8f)
            lineTo(x + 30.dp.toPx(), size.height * 0.8f)
            close()
        }
        drawPath(path, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.10f), Color.Transparent), endY = size.height * 0.8f))
    }
}

private fun DrawScope.fish(time: Float) {
    repeat(6) { i ->
        val direction = if (i % 2 == 0) 1f else -1f
        val phase = (time * (1 + i % 2) + i * 0.23f) % 1f
        val x = if (direction > 0) phase * size.width * 1.4f - size.width * 0.2f else size.width * 1.2f - phase * size.width * 1.4f
        val y = size.height * (0.12f + 0.14f * i) + sin(phase * TAU * 3) * 12.dp.toPx()
        val s = (10 + i * 2).dp.toPx()
        val color = Color(0xFF8FE3FF).copy(alpha = 0.22f)
        drawOval(color, Offset(x - s, y - s * 0.5f), Size(s * 2, s))
        val tail = Path().apply {
            moveTo(x - direction * s * 0.8f, y)
            lineTo(x - direction * s * 1.7f, y - s * 0.6f)
            lineTo(x - direction * s * 1.7f, y + s * 0.6f)
            close()
        }
        drawPath(tail, color)
    }
}

private fun DrawScope.sunset(time: Float) {
    val sun = Offset(size.width * 0.5f, size.height * 0.72f)
    drawCircle(Color(0xFFFFD27A).copy(alpha = 0.12f + 0.04f * sin(time * TAU * 4)), size.width * 0.55f, sun)
    drawCircle(Color(0xFFFFD27A).copy(alpha = 0.35f), size.width * 0.28f, sun)
    repeat(6) { i ->
        val phase = (time + i * 0.19f) % 1f
        val x = phase * (size.width + 240.dp.toPx()) - 160.dp.toPx()
        val y = size.height * (0.08f + 0.11f * i)
        val c = Color.White.copy(alpha = 0.11f)
        drawOval(c, Offset(x, y), Size(130.dp.toPx(), 34.dp.toPx()))
        drawOval(c, Offset(x + 32.dp.toPx(), y - 16.dp.toPx()), Size(70.dp.toPx(), 44.dp.toPx()))
    }
}

private fun DrawScope.forest(time: Float) {
    repeat(11) { i ->
        val x = size.width * i / 10f
        val height = size.height * (0.14f + 0.12f * spread(i, 0.618f))
        val tree = Path().apply {
            moveTo(x, size.height - height)
            lineTo(x + size.width * 0.11f, size.height)
            lineTo(x - size.width * 0.11f, size.height)
            close()
        }
        drawPath(tree, Color.Black.copy(alpha = 0.22f))
    }
    repeat(28) { i ->
        val a = time * TAU * (1 + i % 3) + i * 2.4f
        val center = Offset(
            size.width * spread(i, 0.618f) + sin(a) * 30.dp.toPx(),
            size.height * spread(i, 0.414f) + sin(a * 2) * 18.dp.toPx(),
        )
        val glow = 0.5f + 0.5f * sin(a * 5)
        drawCircle(Color(0xFFD8FF6B).copy(alpha = 0.10f * glow), 9.dp.toPx(), center)
        drawCircle(Color(0xFFF2FFB0).copy(alpha = 0.3f + 0.6f * glow), 2.dp.toPx(), center)
    }
}

private fun DrawScope.space(time: Float) {
    drawCircle(Color(0xFFB44BFF).copy(alpha = 0.10f), size.width * 0.6f, Offset(size.width * 0.1f, size.height * 0.3f))
    drawCircle(Color(0xFF2FB8FF).copy(alpha = 0.08f), size.width * 0.5f, Offset(size.width * 0.95f, size.height * 0.7f))
    stars(time, 90)
    val planet = Offset(size.width * 0.84f, size.height * 0.16f)
    drawCircle(Brush.linearGradient(listOf(Color(0xFFFFB36B), Color(0xFF8A3A8F))), 30.dp.toPx(), planet)
    drawOval(Color.White.copy(alpha = 0.25f), planet - Offset(48.dp.toPx(), 7.dp.toPx()), Size(96.dp.toPx(), 14.dp.toPx()))
    // Ara sıra kayan yıldız.
    val shot = (time * 5) % 1f
    if (shot < 0.18f) {
        val head = Offset(size.width * (0.1f + shot * 4), size.height * (0.1f + shot * 1.6f))
        drawLine(Color.White.copy(alpha = 1f - shot * 5), head, head - Offset(60.dp.toPx(), 24.dp.toPx()), 2.dp.toPx())
    }
}
