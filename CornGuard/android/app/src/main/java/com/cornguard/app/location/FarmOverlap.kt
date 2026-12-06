package com.cornguard.app.location

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Farm boundary overlap (Stage 4), phone copy. Mirrors backend/convex/lib/farmOverlap.ts exactly, so the
 * early warning matches the server's decision. KEEP IN SYNC. The server is authoritative.
 *
 * The overlap is the area of points inside BOTH farms and at least [TOLERANCE_M] from either boundary.
 * GPS jitter and shared edges give no overlap; a real overlap counts even when narrow (about 2 m or more).
 */
object FarmOverlap {

    enum class Kind { PARTIAL, CONTAINED, CONTAINS, SAME_AREA }

    data class Result(val overlapM2: Double, val kind: Kind?)

    /** A point closer than this to a boundary is treated as on the boundary (GPS noise, shared edges). */
    const val TOLERANCE_M = 1.0

    /** Overlaps with less deep area than this are not flagged. */
    const val MIN_OVERLAP_M2 = 10.0

    /** Share of a farm's area the overlap must cover before it counts as one farm lying inside the other. */
    private const val CONTAIN_SHARE = 0.75

    /** Boundaries are simplified by at most this much before comparing. */
    private const val SIMPLIFY_M = 0.3

    /** The sampling grid never exceeds this many points. */
    private const val MAX_SAMPLES = 50_000.0

    private const val M_PER_DEG_LAT = 111_320.0

    private data class XY(val x: Double, val y: Double)

    /** How [newFarm] overlaps [existing]. "CONTAINED" means the new farm lies inside the existing one. */
    fun overlapOf(newFarm: List<GeoPoint>, existing: List<GeoPoint>): Result {
        if (newFarm.size < 3 || existing.size < 3) return Result(0.0, null)
        val origin = newFarm[0]
        val a = simplifyRing(project(newFarm, origin), SIMPLIFY_M)
        val b = simplifyRing(project(existing, origin), SIMPLIFY_M)

        val x0 = max(a.minOf { it.x }, b.minOf { it.x })
        val x1 = min(a.maxOf { it.x }, b.maxOf { it.x })
        val y0 = max(a.minOf { it.y }, b.minOf { it.y })
        val y1 = min(a.maxOf { it.y }, b.maxOf { it.y })
        if (x1 <= x0 || y1 <= y0) return Result(0.0, null)

        // Sampling grid over the shared box, coarse enough to stay within MAX_SAMPLES.
        val step = max(0.5, sqrt(((x1 - x0) * (y1 - y0)) / MAX_SAMPLES))
        var deep = 0L
        var x = x0 + step / 2
        while (x < x1) {
            var y = y0 + step / 2
            while (y < y1) {
                val p = XY(x, y)
                if (insideRing(p, a) && insideRing(p, b) &&
                    distToRing(p, a) >= TOLERANCE_M && distToRing(p, b) >= TOLERANCE_M
                ) {
                    deep++
                }
                y += step
            }
            x += step
        }
        val overlapM2 = deep * step * step
        if (overlapM2 < MIN_OVERLAP_M2) return Result(0.0, null)

        val areaA = ringArea(a)
        val areaB = ringArea(b)
        val fa = overlapM2 / areaA
        val fb = overlapM2 / areaB
        val kind = when {
            fa >= CONTAIN_SHARE && fb >= CONTAIN_SHARE -> Kind.SAME_AREA
            fa >= CONTAIN_SHARE -> Kind.CONTAINED
            fb >= CONTAIN_SHARE -> Kind.CONTAINS
            else -> Kind.PARTIAL
        }
        return Result(Math.round(overlapM2 * 10) / 10.0, kind)
    }

    private fun project(points: List<GeoPoint>, origin: GeoPoint): List<XY> {
        val cosLat = cos(Math.toRadians(origin.lat))
        return points.map { p ->
            XY((p.lng - origin.lng) * cosLat * M_PER_DEG_LAT, (p.lat - origin.lat) * M_PER_DEG_LAT)
        }
    }

    private fun ringArea(ring: List<XY>): Double {
        var sum = 0.0
        for (i in ring.indices) {
            val a = ring[i]
            val b = ring[(i + 1) % ring.size]
            sum += a.x * b.y - b.x * a.y
        }
        return abs(sum) / 2
    }

    private fun distToSegment(p: XY, a: XY, b: XY): Double {
        val dx = b.x - a.x
        val dy = b.y - a.y
        val len2 = dx * dx + dy * dy
        var t = if (len2 == 0.0) 0.0 else ((p.x - a.x) * dx + (p.y - a.y) * dy) / len2
        t = max(0.0, min(1.0, t))
        val ex = a.x + t * dx - p.x
        val ey = a.y + t * dy - p.y
        return sqrt(ex * ex + ey * ey)
    }

    private fun distToRing(p: XY, ring: List<XY>): Double {
        var best = Double.POSITIVE_INFINITY
        for (i in ring.indices) {
            best = min(best, distToSegment(p, ring[i], ring[(i + 1) % ring.size]))
        }
        return best
    }

    /** Ray casting. */
    private fun insideRing(p: XY, ring: List<XY>): Boolean {
        var inside = false
        var j = ring.size - 1
        for (i in ring.indices) {
            val a = ring[i]
            val b = ring[j]
            if ((a.y > p.y) != (b.y > p.y) && p.x < (b.x - a.x) * (p.y - a.y) / (b.y - a.y) + a.x) {
                inside = !inside
            }
            j = i
        }
        return inside
    }

    /** Douglas-Peucker simplification of a closed ring, within [tolerance] metres. Keeps at least 3 points. */
    private fun simplifyRing(ring: List<XY>, tolerance: Double): List<XY> {
        if (ring.size <= 3) return ring
        val closed = ring + ring[0]
        val keep = BooleanArray(closed.size)
        keep[0] = true
        keep[closed.size - 1] = true
        val stack = ArrayDeque<Pair<Int, Int>>()
        stack.addLast(0 to closed.size - 1)
        while (stack.isNotEmpty()) {
            val (s, e) = stack.removeLast()
            var maxD = 0.0
            var idx = -1
            for (i in s + 1 until e) {
                val d = distToSegment(closed[i], closed[s], closed[e])
                if (d > maxD) {
                    maxD = d
                    idx = i
                }
            }
            if (idx != -1 && maxD > tolerance) {
                keep[idx] = true
                stack.addLast(s to idx)
                stack.addLast(idx to e)
            }
        }
        val out = closed.filterIndexed { i, _ -> keep[i] }.dropLast(1)
        return if (out.size >= 3) out else ring
    }
}
