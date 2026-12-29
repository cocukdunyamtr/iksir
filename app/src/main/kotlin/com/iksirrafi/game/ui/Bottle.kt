package com.iksirrafi.game.ui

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
import com.iksirrafi.core.BottleGeometry
import com.iksirrafi.core.BottleStyle
import com.iksirrafi.core.Point
import com.iksirrafi.core.Rules
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

val LiquidColors = listOf(
    Color(0xFFE8384F), Color(0xFF2F6BFF), Color(0xFFFFD21F), Color(0xFF25B45B), Color(0xFF8B3FE0),
    Color(0xFFFF8A1E), Color(0xFFFF77CC), Color(0xFF35D6F2), Color(0xFF9A5B3A), Color(0xFF9AA3B5),
)

const val HEIGHT_RATIO = 3.4f

/** Ağız yarı genişliği (şişe genişliğine oranla). */
val BottleStyle.neck: Float
    get() = when (this) {
        BottleStyle.CLASSIC -> 0.30f
        BottleStyle.TUBE -> 0.40f
        BottleStyle.FLASK -> 0.24f
        BottleStyle.CRYSTAL -> 0.28f
    }

/** Tam dolu şişede sıvı yüzeyinin ağızdan uzaklığı. */
private val BottleStyle.fillLine: Float
    get() = when (this) {
        BottleStyle.CLASSIC -> 0.82f
        BottleStyle.TUBE -> 0.40f
        BottleStyle.FLASK -> 0.95f
        BottleStyle.CRYSTAL -> 0.88f
    }

data class Layer(val color: Int, val units: Float, val hidden: Boolean = false)

/** Sol yarının noktaları verilir, sağ yarı aynalanır. */
private fun mirrored(width: Float, left: List<Point>): List<Point> =
    (left + left.asReversed().map { Point(-it.x, it.y) }).map { Point(it.x * width, it.y * width) }

private fun bottleShape(style: BottleStyle, width: Float): List<Point> {
    val h = HEIGHT_RATIO
    val n = style.neck
    fun arc(radius: Float) = (0..6).map { i ->
        val a = PI - PI / 2 * i / 6
        Point((radius * cos(a)).toFloat(), (h - radius + radius * sin(a)).toFloat())
    }
    val left = when (style) {
        BottleStyle.CLASSIC -> listOf(Point(-n, 0f), Point(-n, 0.38f), Point(-0.43f, 0.52f), Point(-0.5f, 0.74f)) + arc(0.5f)
        BottleStyle.TUBE -> listOf(Point(-n, 0f)) + arc(n)
        BottleStyle.FLASK -> listOf(
            Point(-n, 0f), Point(-n, 0.75f), Point(-0.30f, 1.15f), Point(-0.40f, 1.7f), Point(-0.55f, 2.45f),
            Point(-0.57f, h - 0.5f), Point(-0.52f, h - 0.22f), Point(-0.38f, h - 0.05f), Point(-0.2f, h),
        )
        BottleStyle.CRYSTAL -> listOf(
            Point(-n, 0f), Point(-n, 0.4f), Point(-0.52f, 0.85f), Point(-0.40f, 2.05f),
            Point(-0.52f, h - 0.55f), Point(-0.26f, h),
        )
    }
    return mirrored(width, left)
}

private fun List<Point>.toPath() = Path().also { path ->
    forEachIndexed { i, p -> if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y) }
    path.close()
}

/** Dik şişelerin şekil ve seviye hesapları her karede yinelenmesin diye saklanır. */
class BottleCache(val style: BottleStyle, val width: Float) {
    val upright = bottleShape(style, width)
    val unitArea = BottleGeometry.areaBelow(upright, style.fillLine * width) / Rules.CAPACITY
    private val levels = HashMap<Int, Float>()

    fun uprightLevel(units: Float): Float =
        levels.getOrPut((units * 200).toInt()) { BottleGeometry.levelFor(upright, units * unitArea) }
}

data class Look(
    val angle: Float = 0f,
    val wave: Float = 0f,
    /** Yüzeyin yatıklığı (çalkalanma). */
    val slope: Float = 0f,
    val cap: Float = 0f,
    val time: Float = 0f,
    val symbols: Boolean = false,
    val outline: Color = Color.White.copy(alpha = 0.75f),
)

/** Şişeyi ağız ortası [mouth] olacak şekilde çizer; sıvı yüzeyinin y değerini döndürür. */
fun DrawScope.drawBottle(mouth: Offset, cache: BottleCache, layers: List<Layer>, look: Look): Float {
    val width = cache.width
    val angle = look.angle
    val moved = cache.upright.map { Point(it.x + mouth.x, it.y + mouth.y) }
    val world = if (angle == 0f) moved else BottleGeometry.rotate(moved, angle, Point(mouth.x, mouth.y))
    val path = world.toPath()
    val height = width * HEIGHT_RATIO

    if (angle == 0f) {
        drawOval(
            Color.Black.copy(alpha = 0.25f),
            Offset(mouth.x - width * 0.6f, mouth.y + height - width * 0.08f),
            Size(width * 1.2f, width * 0.26f),
        )
    }
    drawPath(path, Color.White.copy(alpha = 0.09f))

    var surface = world.maxOf { it.y }
    val visible = layers.filter { it.units > 0.001f }
    clipPath(path) {
        var units = 0f
        visible.forEachIndexed { index, layer ->
            units += layer.units
            val top = if (angle == 0f) mouth.y + cache.uprightLevel(units)
            else BottleGeometry.levelFor(world, units * cache.unitArea)
            val color = if (layer.hidden) Color(0xFF3C3763) else LiquidColors[layer.color]
            val brush = Brush.verticalGradient(
                listOf(lerp(color, Color.White, 0.16f), lerp(color, Color.Black, 0.18f)),
                startY = top, endY = surface + 1f,
            )
            val isTop = index == visible.lastIndex
            if (isTop) {
                // Dalgalı ve gerekirse yatık üst yüzey.
                val amplitude = width * (0.018f + 0.06f * look.wave)
                val edge = (0..24).map { i ->
                    val x = mouth.x - height + i * height / 12f
                    val phase = look.time * 2 * PI.toFloat() * 12
                    Offset(x, top + (x - mouth.x) * look.slope + sin(i * 1.7f + phase) * amplitude)
                }
                val body = Path().apply {
                    moveTo(edge.first().x, surface + 1f)
                    edge.forEach { lineTo(it.x, it.y) }
                    lineTo(edge.last().x, surface + 1f)
                    close()
                }
                drawPath(body, brush)
                val line = Path().apply {
                    moveTo(edge.first().x, edge.first().y)
                    edge.forEach { lineTo(it.x, it.y) }
                }
                drawPath(line, lerp(color, Color.White, 0.6f), style = Stroke(width * 0.07f))
            } else {
                drawRect(brush, Offset(mouth.x - height * 1.2f, top), Size(height * 2.4f, surface - top + 1f))
            }
            if (angle == 0f && layer.units > 0.6f) {
                val center = Offset(mouth.x, (top + surface) / 2)
                if (layer.hidden) drawQuestion(center, width * 0.17f)
                else if (look.symbols) drawSymbol(layer.color, center, width * 0.13f)
            }
            surface = top
        }
        // Sıvının içinde yükselen kabarcıklar.
        val bottom = world.maxOf { it.y }
        if (angle == 0f && bottom - surface > width * 0.3f) {
            repeat(5) { k ->
                val phase = (look.time * (9 + k * 2) + k * 0.29f + mouth.x * 0.013f) % 1f
                val x = mouth.x + width * 0.3f * sin(k * 2.1f + phase * 5f)
                val y = bottom - phase * (bottom - surface)
                drawCircle(Color.White.copy(alpha = 0.45f * (1 - phase)), width * (0.025f + 0.01f * (k % 3)), Offset(x, y))
            }
        }
        // Silindir hissi veren gölge.
        drawRect(
            Brush.horizontalGradient(
                listOf(Color.White.copy(alpha = 0.24f), Color.Transparent, Color.Black.copy(alpha = 0.26f)),
                startX = mouth.x - width / 2, endX = mouth.x + width / 2,
            ),
            Offset(mouth.x - height * 1.2f, mouth.y - height * 1.2f),
            Size(height * 2.4f, height * 2.4f),
        )
    }

    drawPath(path, look.outline, style = Stroke(width * 0.055f))
    val neck = cache.style.neck * width
    rotate(angle, mouth) {
        val left = mouth.x - width * (if (cache.style == BottleStyle.TUBE) 0.24f else 0.30f)
        drawLine(
            Color.White.copy(alpha = 0.55f),
            Offset(left, mouth.y + height * 0.55f), Offset(left, mouth.y + height - width * 0.6f),
            width * 0.09f, StrokeCap.Round,
        )
        drawCircle(Color.White.copy(alpha = 0.55f), width * 0.05f, Offset(left, mouth.y + height - width * 0.38f))
        drawRoundRect(
            Color.White.copy(alpha = 0.88f),
            Offset(mouth.x - neck - width * 0.08f, mouth.y - width * 0.07f),
            Size(neck * 2 + width * 0.16f, width * 0.13f), CornerRadius(width * 0.07f),
        )
        if (look.cap > 0.01f) {
            val drop = (1f - look.cap) * width * 1.2f
            val alpha = look.cap.coerceIn(0f, 1f)
            drawRoundRect(
                Color(0xFFB9792F).copy(alpha = alpha),
                Offset(mouth.x - neck, mouth.y - width * 0.36f - drop),
                Size(neck * 2, width * 0.34f), CornerRadius(width * 0.08f),
            )
            drawRoundRect(
                Gold.copy(alpha = alpha),
                Offset(mouth.x - neck - width * 0.05f, mouth.y - width * 0.42f - drop),
                Size(neck * 2 + width * 0.1f, width * 0.13f), CornerRadius(width * 0.06f),
            )
        }
    }
    return surface
}

private fun DrawScope.drawQuestion(c: Offset, r: Float) {
    val ink = Color.White.copy(alpha = 0.85f)
    val stroke = Stroke(r * 0.34f, cap = StrokeCap.Round)
    val path = Path().apply {
        moveTo(c.x - r * 0.55f, c.y - r * 0.45f)
        cubicTo(c.x - r * 0.45f, c.y - r * 1.2f, c.x + r * 0.75f, c.y - r * 1.15f, c.x + r * 0.55f, c.y - r * 0.35f)
        cubicTo(c.x + r * 0.45f, c.y, c.x, c.y, c.x, c.y + r * 0.35f)
    }
    drawPath(path, ink, style = stroke)
    drawCircle(ink, r * 0.2f, Offset(c.x, c.y + r * 0.82f))
}

/** Renkleri ayırt etmeyi kolaylaştıran basit şekiller. */
private fun DrawScope.drawSymbol(color: Int, c: Offset, r: Float) {
    val ink = Color.Black.copy(alpha = 0.55f)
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
        5 -> drawCircle(ink, r * 0.75f, c, style = Stroke(r * 0.45f))
        6 -> { line(0f, -0.9f, 0f, 0.9f); line(-0.9f, 0f, 0.9f, 0f) }
        7 -> { line(-0.9f, -0.35f, 0.9f, -0.35f); line(-0.9f, 0.45f, 0.9f, 0.45f) }
        8 -> polygon(-1f to -0.8f, 1f to -0.8f, 0f to 1f)
        else -> { line(-0.45f, -0.8f, -0.45f, 0.8f); line(0.45f, -0.8f, 0.45f, 0.8f) }
    }
}
