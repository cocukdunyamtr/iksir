package com.iksirrafi.game.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.iksirrafi.core.Move
import com.iksirrafi.core.Rules
import com.iksirrafi.core.Tube
import com.iksirrafi.core.BottleStyle
import com.iksirrafi.game.Burst
import com.iksirrafi.game.Pour
import com.iksirrafi.game.Shake
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

private fun ease(value: Float) = FastOutSlowInEasing.transform(value.coerceIn(0f, 1f))

@Composable
fun BottleBoard(
    tubes: List<Tube>,
    selected: Int?,
    pour: Pour?,
    shake: Shake?,
    hint: Move?,
    hidden: List<Int>,
    symbols: Boolean,
    style: BottleStyle,
    burst: Burst?,
    celebrating: Boolean,
    level: Int,
    onTap: (Int) -> Unit,
    onPourFinished: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = LocalStrings.current
    val pourProgress = remember(pour?.id) { Animatable(0f) }
    LaunchedEffect(pour?.id) {
        if (pour != null) {
            pourProgress.animateTo(1f, tween(900, easing = LinearEasing))
            onPourFinished(pour.id)
        }
    }
    val shakeProgress = remember(shake?.id) { Animatable(0f) }
    LaunchedEffect(shake?.id) {
        if (shake != null) shakeProgress.animateTo(1f, tween(380, easing = LinearEasing))
    }
    val pulse by rememberInfiniteTransition(label = "hint").animateFloat(
        0f, 1f, infiniteRepeatable(tween(650), RepeatMode.Reverse), label = "pulse",
    )

    // Sürekli zaman: kabarcıklar ve dalgalar için.
    val clock by rememberInfiniteTransition(label = "clock").animateFloat(
        0f, 1f, infiniteRepeatable(tween(20_000, easing = LinearEasing), RepeatMode.Restart), label = "time",
    )
    val entrance = remember(level) { Animatable(0f) }
    LaunchedEffect(level) { entrance.animateTo(1f, tween(900, easing = LinearEasing)) }
    val burstProgress = remember(burst?.id) { Animatable(0f) }
    LaunchedEffect(burst?.id) {
        if (burst != null) burstProgress.animateTo(1f, tween(1100, easing = LinearEasing))
    }
    var settling by remember { mutableStateOf<Int?>(null) }
    val settle = remember { Animatable(1f) }
    LaunchedEffect(pour?.id) {
        if (pour != null) settling = pour.move.to
    }
    LaunchedEffect(pour == null) {
        if (pour == null && settling != null) {
            settle.snapTo(0f)
            settle.animateTo(1f, tween(900, easing = LinearEasing))
        }
    }
    val dance = remember(celebrating) { Animatable(0f) }
    LaunchedEffect(celebrating) {
        if (celebrating) dance.animateTo(1f, tween(1500, easing = LinearEasing))
    }

    BoxWithConstraints(modifier) {
        val density = LocalDensity.current
        val boardWidth = constraints.maxWidth.toFloat()
        val boardHeight = constraints.maxHeight.toFloat()
        val count = tubes.size
        val rows = if (count <= 4) 1 else if (count <= 10) 2 else 3
        val columns = ceil(count / rows.toFloat()).toInt()
        val cell = boardWidth / columns
        val width = minOf(
            cell * 0.66f,
            boardHeight / (rows * (HEIGHT_RATIO + 0.95f) + 0.3f),
            with(density) { 70.dp.toPx() },
        )
        val height = width * HEIGHT_RATIO
        val rowHeight = height + width * 0.95f
        val cache = remember(style, width) { BottleCache(style, width) }
        val top = (boardHeight - rows * rowHeight) / 2 + width * 0.7f
        val mouths = List(count) { i ->
            val row = i / columns
            val inRow = min(columns, count - row * columns)
            val start = (boardWidth - inRow * cell) / 2
            Offset(start + cell * (i % columns) + cell / 2, top + row * rowHeight)
        }
        val lifts = List(count) { i ->
            key(i) { animateFloatAsState(if (selected == i) 1f else 0f, spring(Spring.DampingRatioMediumBouncy), label = "lift") }
        }
        val caps = List(count) { i ->
            val closed = Rules.isComplete(tubes[i]) && pour?.move?.to != i
            key(i) { animateFloatAsState(if (closed) 1f else 0f, spring(0.5f, Spring.StiffnessLow), label = "cap") }
        }

        Canvas(Modifier.fillMaxSize()) {
            val p = pourProgress.value
            val fraction = ((p - 0.25f) / 0.5f).coerceIn(0f, 1f)

            fun layers(i: Int): List<Layer> {
                val move = pour?.move
                if (pour == null || move == null || (i != move.from && i != move.to)) {
                    return tubes[i].mapIndexed { k, c -> Layer(c, 1f, k < hidden.getOrElse(i) { 0 }) }
                }
                val secret = pour.hiddenBefore.getOrElse(i) { 0 }
                val before = pour.before[i].mapIndexed { k, c -> Layer(c, 1f, k < secret) }
                if (i == move.to) return before + Layer(pour.before[move.from].last(), move.count * fraction)
                return before.take(before.size - move.count) + Layer(before.last().color, move.count * (1f - fraction))
            }

            fun home(i: Int): Offset {
                val wobble = if (shake?.index == i) {
                    val s = shakeProgress.value
                    sin(s * 6 * PI.toFloat()) * width * 0.14f * (1 - s)
                } else 0f
                // Seviye başında şişeler sırayla düşüp yaylanır.
                val e = ((entrance.value - i * 0.035f) / 0.5f).coerceIn(0f, 1f)
                val falling = -(1 - e) * (1 - e) * boardHeight * 0.5f - sin(e * PI.toFloat()) * width * 0.25f * e
                // Kazanınca şişeler dalga hâlinde zıplar.
                val d = dance.value
                val jump = if (celebrating && tubes[i].isNotEmpty()) {
                    -abs(sin((d * 3f - i * 0.12f).coerceAtLeast(0f) * PI.toFloat())) * width * 0.55f * (1 - d * 0.5f)
                } else 0f
                return mouths[i] + Offset(wobble, -lifts[i].value * width * 0.45f + falling + jump)
            }

            val surfaces = FloatArray(count)
            fun draw(i: Int, mouth: Offset, angle: Float) {
                val invalid = shake?.index == i && shakeProgress.value < 0.99f
                val complete = Rules.isComplete(tubes[i]) && pour?.move?.to != i
                val outline = when {
                    invalid -> Color(0xFFFF5A6E)
                    selected == i -> Gold
                    complete -> Gold.copy(alpha = 0.9f)
                    else -> Color.White.copy(alpha = 0.75f)
                }
                if (complete) {
                    val color = LiquidColors[tubes[i].first()]
                    val center = mouth + Offset(0f, height * 0.6f)
                    drawCircle(
                        Brush.radialGradient(
                            listOf(color.copy(alpha = 0.35f + 0.15f * pulse), Color.Transparent),
                            center, width * 1.5f,
                        ),
                        width * 1.5f, center,
                    )
                }
                if (hint != null && (hint.from == i || hint.to == i)) {
                    val glow = if (hint.from == i) Color(0xFF6CFFB0) else Gold
                    drawRoundRect(
                        glow.copy(alpha = 0.18f + 0.3f * pulse),
                        mouth + Offset(-width * 0.68f, -width * 0.4f),
                        Size(width * 1.36f, height + width * 0.6f), CornerRadius(width * 0.5f),
                    )
                    // Kaynakta yukarı, hedefte aşağı ok.
                    val tip = mouth.y - width * (if (hint.from == i) 0.62f else 0.28f) - pulse * width * 0.12f
                    val base = tip + if (hint.from == i) width * 0.25f else -width * 0.25f
                    val arrow = Path().apply {
                        moveTo(mouth.x, tip)
                        lineTo(mouth.x - width * 0.22f, base)
                        lineTo(mouth.x + width * 0.22f, base)
                        close()
                    }
                    drawPath(arrow, glow)
                }
                val pouring = pour != null && (pour.move.to == i || pour.move.from == i)
                val s = settle.value
                val sloshing = settling == i && pour == null && s < 1f
                val look = Look(
                    angle = angle,
                    wave = if (pouring) sin(fraction * PI.toFloat()) else if (sloshing) 1f - s else 0f,
                    slope = if (sloshing) sin(s * 7 * PI.toFloat()) * 0.22f * (1 - s) else 0f,
                    cap = caps[i].value,
                    time = clock,
                    symbols = symbols,
                    outline = outline,
                )
                surfaces[i] = drawBottle(mouth, cache, layers(i), look)
            }

            val source = pour?.move?.from
            for (i in 0 until count) if (i != source) draw(i, home(i), 0f)

            if (pour != null) {
                val move = pour.move
                val from = home(move.from)
                val to = home(move.to)
                val side = when {
                    to.x > from.x + 1f -> 1f
                    to.x < from.x - 1f -> -1f
                    else -> if (to.x > size.width / 2) 1f else -1f
                }
                val motion = if (p < 0.75f) ease(p / 0.25f) else 1f - ease((p - 0.75f) / 0.25f)
                val remaining = pour.before[move.from].size - move.count * fraction
                val maxAngle = 84f - 7f * remaining
                val lipRadians = maxAngle * PI.toFloat() / 180
                val neck = style.neck * width
                val target = Offset(to.x - side * neck * cos(lipRadians), to.y - width * 0.55f)
                val mouth = from + (target - from) * motion
                val angle = side * maxAngle * motion
                draw(move.from, mouth, angle)
                if (p > 0.25f && p < 0.75f) {
                    val radians = angle * PI.toFloat() / 180
                    val lip = mouth + Offset(side * neck * cos(radians), side * neck * sin(radians))
                    val color = LiquidColors[pour.before[move.from].last()]
                    val end = Offset(to.x, surfaces[move.to])
                    val stream = Path().apply {
                        moveTo(lip.x, lip.y)
                        quadraticTo(to.x, lip.y, end.x, end.y)
                    }
                    drawPath(stream, color, style = Stroke(width * 0.14f, cap = StrokeCap.Round))
                    drawPath(stream, Color.White.copy(alpha = 0.45f), style = Stroke(width * 0.04f, cap = StrokeCap.Round))
                    // Sıçrayan damlalar.
                    repeat(8) { k ->
                        val t = (fraction * 6 + k * 0.125f) % 1f
                        val dx = (k - 3.5f) * width * 0.09f * t
                        val dy = -sin(t * PI.toFloat()) * width * (0.25f + 0.05f * (k % 3))
                        drawCircle(color.copy(alpha = 1 - t), width * 0.05f, end + Offset(dx, dy))
                    }
                }
            }

            // Tamamlanan şişede havai fişek, açılan gizli renkte ışıltı.
            val b = burstProgress.value
            if (burst != null && burst.index < count && b < 1f) {
                val big = burst.count > 0
                val center = mouths[burst.index] + Offset(0f, if (big) 0f else height * 0.5f)
                val particles = if (big) 36 else 12
                repeat(particles) { k ->
                    val a = k * 2 * PI.toFloat() / particles + k % 3 * 0.2f
                    val reach = width * (if (big) 1.2f + (k % 4) * 0.45f else 0.9f)
                    val distance = reach * ease(b)
                    val position = center + Offset(cos(a) * distance, sin(a) * distance + b * b * width * (if (big) 1.4f else 0f))
                    val color = if (k % 3 == 0) Color.White else if (big) LiquidColors[k % 8] else Gold
                    drawCircle(color.copy(alpha = 1 - b), width * (0.1f - 0.05f * b), position)
                }
                drawCircle(Color.White.copy(alpha = (0.7f - b).coerceAtLeast(0f)), width * 2f * b, center, style = Stroke(width * 0.08f))
            }
        }

        // Dokunma ve ekran okuyucu alanları.
        mouths.forEachIndexed { i, mouth ->
            val description = "${strings.bottle} ${i + 1}: " +
                if (tubes[i].isEmpty()) strings.empty else tubes[i].indices.joinToString {
                    if (it < hidden.getOrElse(i) { 0 }) strings.hidden else strings.colorNames[tubes[i][it]]
                }
            Box(
                Modifier
                    .offset { IntOffset((mouth.x - cell / 2).toInt(), (mouth.y - width * 0.45f).toInt()) }
                    .size(with(density) { cell.toDp() }, with(density) { (height + width * 0.8f).toDp() })
                    .semantics { contentDescription = description }
                    .clickable(remember { MutableInteractionSource() }, indication = null) { onTap(i) },
            )
        }
    }
}
