package com.victorious.gps

import com.victorious.gps.domain.Coordinates
import com.victorious.gps.domain.Route
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RouteTest {
    private val a = Coordinates(0.0, 0.0)
    private val b = Coordinates(0.0, 0.01)   // ~1112 m east of a
    private val c = Coordinates(0.01, 0.01)  // ~1112 m north of b

    private fun route(vararg p: Coordinates, kmh: Double = 36.0) =
        (Route.of(p.toList(), kmh) as Route.Result.Valid).route

    @Test fun distanceMatchesHaversine() {
        assertEquals(1111.95, Route.distanceMeters(a, b), 0.5)
        // Paris to London, about 344 km.
        assertEquals(343_900.0, Route.distanceMeters(Coordinates(48.8566, 2.3522), Coordinates(51.5074, -0.1278)), 1_000.0)
    }

    @Test fun bearings() {
        assertEquals(90f, Route.bearingDegrees(a, b), 0.01f)
        assertEquals(0f, Route.bearingDegrees(b, c), 0.01f)
        assertEquals(270f, Route.bearingDegrees(b, a), 0.01f)
        assertEquals(180f, Route.bearingDegrees(c, b), 0.01f)
    }

    @Test fun movesAlongSegmentsAtTheSetSpeed() {
        val r = route(a, b, c, kmh = 36.0) // 10 m/s
        assertEquals(2223.9, r.totalMeters, 1.0)
        assertEquals(222.39, r.durationSeconds, 0.2)

        val start = r.positionAt(0.0)
        assertEquals(a, start.coordinates)
        assertEquals(10f, start.speed, 0.001f)
        assertEquals(2, start.nextPoint)

        val half = r.positionAt(r.durationSeconds / 4) // half of the first segment
        assertEquals(0.005, half.coordinates.longitude, 1e-6)
        assertEquals(0.0, half.coordinates.latitude, 1e-9)
        assertEquals(90f, half.bearing, 0.01f)

        val second = r.positionAt(r.durationSeconds * 0.75)
        assertEquals(3, second.nextPoint)
        assertEquals(0f, second.bearing, 0.01f)
        assertFalse(second.finished)
    }

    @Test fun holdsTheLastPointWhenDone() {
        val r = route(a, b)
        val end = r.positionAt(r.durationSeconds + 100)
        assertTrue(end.finished)
        assertEquals(b, end.coordinates)
        assertEquals(0f, end.speed, 0f)
        assertEquals(90f, end.bearing, 0.01f)
        assertEquals(a, r.positionAt(-5.0).coordinates) // negative time clamps to the start
    }

    @Test fun repeatedPointsAreSkippedOver() {
        val r = route(a, a, b)
        assertEquals(b, r.positionAt(r.durationSeconds + 1).coordinates)
        assertEquals(3, r.positionAt(1.0).nextPoint)
    }

    @Test fun crossesTheAntimeridianTheShortWay() {
        val p = Route.interpolate(Coordinates(0.0, 179.9), Coordinates(0.0, -179.9), 0.5)
        assertEquals(180.0, kotlin.math.abs(p.longitude), 1e-9)
        val q = Route.interpolate(Coordinates(0.0, 179.9), Coordinates(0.0, -179.9), 0.75)
        assertEquals(-179.95, q.longitude, 1e-9)
    }

    @Test fun rejectsBadRoutes() {
        fun reason(points: List<Coordinates>, kmh: Double) = (Route.of(points, kmh) as Route.Result.Invalid).reason
        assertEquals("Pick at least 2 points", reason(listOf(a), 5.0))
        assertTrue(reason(List(21) { Coordinates(it * 0.001, 0.0) }, 5.0).contains("at most 20"))
        assertTrue(reason(listOf(a, b), 0.5).contains("Speed"))
        assertTrue(reason(listOf(a, b), 500.0).contains("Speed"))
        assertTrue(reason(listOf(a, b), Double.NaN).contains("Speed"))
        assertEquals("The points are all in the same place", reason(listOf(a, a), 5.0))
        assertTrue(Route.of(listOf(a, Coordinates(95.0, 0.0)), 5.0) is Route.Result.Invalid)
    }
}
