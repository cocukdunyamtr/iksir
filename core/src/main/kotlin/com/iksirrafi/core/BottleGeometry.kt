package com.iksirrafi.core

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

data class Point(val x: Float, val y: Float)

/** Eğik şişede sıvı yüzeyinin yatay kalması için alan hesapları. y aşağı doğru artar. */
object BottleGeometry {
    fun rotate(points: List<Point>, degrees: Float, center: Point): List<Point> {
        val r = Math.toRadians(degrees.toDouble())
        val c = cos(r).toFloat()
        val s = sin(r).toFloat()
        return points.map {
            val dx = it.x - center.x
            val dy = it.y - center.y
            Point(center.x + dx * c - dy * s, center.y + dx * s + dy * c)
        }
    }

    /** Çokgenin y = level çizgisinin altında (ekranda) kalan alanı. */
    fun areaBelow(polygon: List<Point>, level: Float): Float {
        val out = ArrayList<Point>(polygon.size + 4)
        for (i in polygon.indices) {
            val a = polygon[i]
            val b = polygon[(i + 1) % polygon.size]
            val aIn = a.y >= level
            val bIn = b.y >= level
            if (aIn) out.add(a)
            if (aIn != bIn) {
                val t = (level - a.y) / (b.y - a.y)
                out.add(Point(a.x + (b.x - a.x) * t, level))
            }
        }
        var sum = 0f
        for (i in out.indices) {
            val a = out[i]
            val b = out[(i + 1) % out.size]
            sum += a.x * b.y - b.x * a.y
        }
        return abs(sum) / 2f
    }

    /** Altında verilen alan kalan yatay çizginin y değeri. */
    fun levelFor(polygon: List<Point>, area: Float): Float {
        var low = polygon.minOf { it.y }
        var high = polygon.maxOf { it.y }
        repeat(18) {
            val mid = (low + high) / 2
            if (areaBelow(polygon, mid) > area) low = mid else high = mid
        }
        return (low + high) / 2
    }
}
