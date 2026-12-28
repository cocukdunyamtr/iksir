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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.iksirrafi.core.BottleGeometry
import com.iksirrafi.core.Move
import com.iksirrafi.core.Point
import com.iksirrafi.core.Rules
import com.iksirrafi.core.Tube
import com.iksirrafi.game.Pour
import com.iksirrafi.game.Shake
import kotlin.math.PI
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

val LiquidColors = listOf(
    Color(0xFFE8384F), Color(0xFF2F6BFF), Color(0xFFFFD21F), Color(0xFF25B45B), Color(0xFF8B3FE0),
    Color(0xFFFF8A1E), Color(0xFFFF77CC), Color(0xFF35D6F2), Color(0xFF9A5B3A), Color(0xFF9AA3B5),
)

private const val HEIGHT_RATIO = 3.4f
private const val NECK = 0.30f

private data class Layer(val color: Int, val units: Float)

/** Şişenin iç hacmi; ağız ortası (0,0) noktasındadır. */
private fun bottleShape(width: Float): List<Point> {
    val height = width * HEIGHT_RATIO
    val radius = width * 0.5f
    return buildList {
        add(Point(-NECK * width, 0f))
        add(Point(-NECK * width, 0.38f * width))
        add(Point(-0.43f * width, 0.52f * width))
        add(Point(-radius, 0.74f * width))
        for (i in 0..12) {
            val a = PI - PI * i / 12
            add(Point((radius * cos(a)).toFloat(), (height - radius + radius * sin(a)).toFloat()))
        }
        add(Point(radius, 0.74f * width))
        add(Point(0.43f * width, 0.52f * width))
        add(Point(NECK * width, 0.38f * width))
        add(Point(NECK * width, 0f))
    }
}

private fun List<Point>.toPath() = Path().also { path ->
    forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
    path.close()
}

private fun ease(value: Float) = FastOutSlowInEasing.transform(value.coerceIn(0f, 1f))

/** Bir şişeyi çizer ve sıvı yüzeyinin ekrandaki y değerini döndürür. */
private fun DrawScope.drawBottle(
    mouth: Offset,
    width: Float,
    angle: Float,
    layers: List<Layer>,
    symbols: Boolean,
    wave: Float,
    cap: Float,
    outline: Color,
): Float {
    val pivot = Point(mouth.x, mouth.y)
    val upright = bottleShape(width)
    val unitArea = BottleGeometry.areaBelow(upright, 0.82f * width) / Rules.CAPACITY
    val world = BottleGeometry.rotate(upright.map { Point(it.x + mouth.x, it.y + mouth.y) }, angle, pivot)
    val path = world.toPath()
    val height = width * HEIGHT_RATIO

    if (angle == 0f) {
        drawOval(
            Color.Black.copy(alpha = 0.22f),
            Offset(mouth.x - width * 0.55f, mouth.y + height - width * 0.08f),
            Size(width * 1.1f, width * 0.24f),
        )
    }
    drawPath(path, Color.White.copy(alpha = 0.08f))

    var surface = world.maxOf { it.y }
    var topColor: Color? = null
    clipPath(path) {
        var units = 0f
        for (layer in layers) {
            if (layer.units <= 0.001f) continue
            units += layer.units
            val top = BottleGeometry.levelFor(world, units * unitArea)
            val color = LiquidColors[layer.color]
            drawRect(color, Offset(mouth.x - height * 1.2f, top), Size(height * 2.4f, surface - top + 1f))
            if (symbols && angle == 0f && layer.units > 0.6f) {
                drawSymbol(layer.color, Offset(mouth.x, (top + surface) / 2), width * 0.13f)
            }
            surface = top
            topColor = color
        }
        topColor?.let { color ->
            // Parlak, hafif dalgalı yüzey.
            val amplitude = width * (0.015f + 0.04f * wave)
            val line = Path()
            line.moveTo(mouth.x - height, surface)
            var x = mouth.x - height
            var i = 0
            while (x < mouth.x + height) {
                x += width * 0.12f
                line.lineTo(x, surface + sin(i++ * 1.3f + wave * 18f) * amplitude)
            }
            drawPath(line, lerp(color, Color.White, 0.55f), style = Stroke(width * 0.07f))
        }
        // Silindir hissi veren gölge.
        drawRect(
            Brush.horizontalGradient(
                listOf(Color.White.copy(alpha = 0.22f), Color.Transparent, Color.Black.copy(alpha = 0.24f)),
                startX = mouth.x - width / 2, endX = mouth.x + width / 2,
            ),
            Offset(mouth.x - height * 1.2f, mouth.y - height * 1.2f),
            Size(height * 2.4f, height * 2.4f),
        )
    }

    drawPath(path, outline, style = Stroke(width * 0.055f))
    rotate(angle, mouth) {
        drawLine(
            Color.White.copy(alpha = 0.55f),
            Offset(mouth.x - width * 0.32f, mouth.y + width * 0.95f),
            Offset(mouth.x - width * 0.32f, mouth.y + height - width * 0.65f),
            width * 0.09f, StrokeCap.Round,
        )
        drawCircle(Color.White.copy(alpha = 0.55f), width * 0.05f, Offset(mouth.x - width * 0.32f, mouth.y + height - width * 0.42f))
        drawRoundRect(
            Color.White.copy(alpha = 0.85f),
            Offset(mouth.x - width * 0.38f, mouth.y - width * 0.07f),
            Size(width * 0.76f, width * 0.13f), CornerRadius(width * 0.07f),
        )
        if (cap > 0.01f) {
            val drop = (1f - cap) * width * 0.9f
            drawRoundRect(
                Gold.copy(alpha = cap.coerceIn(0f, 1f)),
                Offset(mouth.x - width * 0.34f, mouth.y - width * 0.34f - drop),
                Size(width * 0.68f, width * 0.36f), CornerRadius(width * 0.1f),
            )
        }
    }
    return surface
}

/** Renkleri ayırt etmeyi kolaylaştıran basit şekiller. */
private fun DrawScope.drawSymbol(color: Int, c: Offset, r: Float) {
    val ink = Color.Black.copy(alpha = 0.55f)
    val stroke = Stroke(r * 0.45f, cap = StrokeCap.Round)
    fun polygon(vararg points: Pair<Float, Float>) {
        val path = Path()
        points.forEachIndexed { i, (x, y) ->
            if (i == 0) path.moveTo(c.x + x * r, c.y + y * r) else path.lineTo(c.x + x * r, c.y + y * r)
        }
        path.close()
        drawPath(path, ink)
    }
    fun line(x1: Float, y1: Float, x2: Float, y2: Float) =
        drawLine(ink, Offset(c.x + x1 * r, c.y + y1 * r), Offset(c.x + x2 * r, c.y + y2 * r), r * 0.45f, StrokeCap.Round)
    when (color) {
        0 -> drawCircle(ink, r * 0.85f, c)
        1 -> drawRect(ink, Offset(c.x - r * 0.75f, c.y - r * 0.75f), Size(r * 1.5f, r * 1.5f))
        2 -> polygon(0f to -1f, 1f to 0.8f, -1f to 0.8f)
        3 -> polygon(0f to -1.1f, 0.8f to 0f, 0f to 1.1f, -0.8f to 0f)
        4 -> { line(-0.8f, -0.8f, 0.8f, 0.8f); line(-0.8f, 0.8f, 0.8f, -0.8f) }
        5 -> drawCircle(ink, r * 0.75f, c, style = stroke)
        6 -> { line(0f, -0.9f, 0f, 0.9f); line(-0.9f, 0f, 0.9f, 0f) }
        7 -> { line(-0.9f, -0.35f, 0.9f, -0.35f); line(-0.9f, 0.45f, 0.9f, 0.45f) }
        8 -> polygon(-1f to -0.8f, 1f to -0.8f, 0f to 1f)
        else -> { line(-0.45f, -0.8f, -0.45f, 0.8f); line(0.45f, -0.8f, 0.45f, 0.8f) }
    }
}

@Composable
fun BottleBoard(
    tubes: List<Tube>,
    selected: Int?,
    pour: Pour?,
    shake: Shake?,
    hint: Move?,
    symbols: Boolean,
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
                    return tubes[i].map { Layer(it, 1f) }
                }
                val before = pour.before[i]
                if (i == move.to) {
                    return before.map { Layer(it, 1f) } + Layer(pour.before[move.from].last(), move.count * fraction)
                }
                val kept = before.size - move.count
                return before.take(kept).map { Layer(it, 1f) } + Layer(before.last(), move.count * (1f - fraction))
            }

            fun home(i: Int): Offset {
                val wobble = if (shake?.index == i) {
                    val s = shakeProgress.value
                    sin(s * 6 * PI.toFloat()) * width * 0.14f * (1 - s)
                } else 0f
                return mouths[i] + Offset(wobble, -lifts[i].value * width * 0.45f)
            }

            val surfaces = FloatArray(count)
            fun draw(i: Int, mouth: Offset, angle: Float) {
                val invalid = shake?.index == i && shakeProgress.value < 0.99f
                val outline = when {
                    invalid -> Color(0xFFFF5A6E)
                    selected == i -> Gold
                    else -> Color.White.copy(alpha = 0.75f)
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
                val wave = if (pour != null && (pour.move.to == i || pour.move.from == i)) sin(fraction * PI.toFloat()) else 0f
                surfaces[i] = drawBottle(mouth, width, angle, layers(i), symbols, wave, caps[i].value, outline)
                // Şişe tamamlanınca kısa bir ışıltı.
                val c = caps[i].value
                if (c > 0.05f && c < 0.98f) {
                    repeat(8) { k ->
                        val a = k * PI.toFloat() / 4
                        val distance = width * (0.3f + c)
                        drawCircle(
                            Gold.copy(alpha = (1 - c).coerceIn(0f, 1f)), width * 0.07f,
                            mouth + Offset(cos(a) * distance, sin(a) * distance),
                        )
                    }
                }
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
                val target = Offset(to.x - side * NECK * width * cos(lipRadians), to.y - width * 0.55f)
                val mouth = from + (target - from) * motion
                val angle = side * maxAngle * motion
                draw(move.from, mouth, angle)
                if (p > 0.25f && p < 0.75f) {
                    val radians = angle * PI.toFloat() / 180
                    val lip = mouth + Offset(side * NECK * width * cos(radians), side * NECK * width * sin(radians))
                    val color = LiquidColors[pour.before[move.from].last()]
                    val end = Offset(to.x, surfaces[move.to])
                    val stream = Path().apply {
                        moveTo(lip.x, lip.y)
                        quadraticTo(to.x, lip.y, end.x, end.y)
                    }
                    drawPath(stream, color, style = Stroke(width * 0.13f, cap = StrokeCap.Round))
                    drawPath(stream, Color.White.copy(alpha = 0.4f), style = Stroke(width * 0.035f, cap = StrokeCap.Round))
                    drawCircle(color, width * (0.1f + 0.04f * pulse), end)
                }
            }
        }

        // Dokunma ve ekran okuyucu alanları.
        mouths.forEachIndexed { i, mouth ->
            val description = "${strings.bottle} ${i + 1}: " +
                if (tubes[i].isEmpty()) strings.empty else tubes[i].joinToString { strings.colorNames[it] }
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
