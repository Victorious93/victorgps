package com.victorious.gps.domain

import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * A simple route between saved points at a set speed (ROADMAP G3), for testing apps that track movement.
 * The mock moves along straight segments between the points, then stays on the last point until the user
 * stops it (or the auto-stop timer does). Pure Kotlin so it can be unit-tested.
 */
class Route private constructor(val points: List<Coordinates>, val speedMetersPerSecond: Double) {

    /** Length of each segment in meters. */
    private val segments: List<Double> = points.zipWithNext { a, b -> distanceMeters(a, b) }

    val totalMeters: Double = segments.sum()

    /** Seconds from the first point to the last one. */
    val durationSeconds: Double = totalMeters / speedMetersPerSecond

    data class Position(
        val coordinates: Coordinates,
        /** Degrees clockwise from north, 0 until the route moves. */
        val bearing: Float,
        /** Meters per second; 0 once the last point is reached. */
        val speed: Float,
        /** Index of the point the mock is heading to (1-based count for display: `nextPoint` of `points.size`). */
        val nextPoint: Int,
        val finished: Boolean,
    )

    /** Where the mock is [elapsedSeconds] after the route started. */
    fun positionAt(elapsedSeconds: Double): Position {
        var travelled = (elapsedSeconds.coerceAtLeast(0.0)) * speedMetersPerSecond
        for (i in segments.indices) {
            val len = segments[i]
            val a = points[i]
            val b = points[i + 1]
            if (travelled < len) {
                val f = if (len == 0.0) 1.0 else travelled / len
                return Position(
                    interpolate(a, b, f), bearingDegrees(a, b), speedMetersPerSecond.toFloat(),
                    nextPoint = i + 2, finished = false,
                )
            }
            travelled -= len
        }
        val last = points.last()
        val lastBearing = if (points.size >= 2) bearingDegrees(points[points.size - 2], last) else 0f
        return Position(last, lastBearing, 0f, nextPoint = points.size, finished = true)
    }

    companion object {
        const val MIN_POINTS = 2
        const val MAX_POINTS = 20
        const val MIN_SPEED_KMH = 1.0
        const val MAX_SPEED_KMH = 200.0
        private const val EARTH_RADIUS_M = 6_371_008.8

        /** Builds a route, or returns the reason it cannot be built. */
        fun of(points: List<Coordinates>, speedKmh: Double): Result {
            if (points.size < MIN_POINTS) return Result.Invalid("Pick at least $MIN_POINTS points")
            if (points.size > MAX_POINTS) return Result.Invalid("A route can have at most $MAX_POINTS points")
            for (p in points) {
                val r = CoordinateValidator.validate(p.latitude, p.longitude)
                if (r is CoordinateResult.Invalid) return Result.Invalid(r.reason)
            }
            if (!speedKmh.isFinite() || speedKmh < MIN_SPEED_KMH || speedKmh > MAX_SPEED_KMH) {
                return Result.Invalid("Speed must be between ${MIN_SPEED_KMH.toInt()} and ${MAX_SPEED_KMH.toInt()} km/h")
            }
            val route = Route(points.toList(), speedKmh / 3.6)
            if (route.totalMeters < 1.0) return Result.Invalid("The points are all in the same place")
            return Result.Valid(route)
        }

        /** Great-circle distance (haversine). */
        fun distanceMeters(a: Coordinates, b: Coordinates): Double {
            val lat1 = Math.toRadians(a.latitude)
            val lat2 = Math.toRadians(b.latitude)
            val dLat = lat2 - lat1
            val dLng = Math.toRadians(b.longitude - a.longitude)
            val h = sin(dLat / 2) * sin(dLat / 2) + cos(lat1) * cos(lat2) * sin(dLng / 2) * sin(dLng / 2)
            return 2 * EARTH_RADIUS_M * asin(min(1.0, sqrt(h)))
        }

        /** Initial bearing from [a] to [b], 0..360 degrees clockwise from north. */
        fun bearingDegrees(a: Coordinates, b: Coordinates): Float {
            val lat1 = Math.toRadians(a.latitude)
            val lat2 = Math.toRadians(b.latitude)
            val dLng = Math.toRadians(b.longitude - a.longitude)
            val y = sin(dLng) * cos(lat2)
            val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLng)
            val deg = Math.toDegrees(atan2(y, x))
            return ((deg + 360.0) % 360.0).toFloat()
        }

        /**
         * Point a fraction [f] of the way from [a] to [b]. Linear in latitude and longitude, which is close enough
         * for the short hops of a test route; across the antimeridian it takes the shorter way round.
         */
        fun interpolate(a: Coordinates, b: Coordinates, f: Double): Coordinates {
            var dLng = b.longitude - a.longitude
            if (dLng > 180) dLng -= 360 else if (dLng < -180) dLng += 360
            var lng = a.longitude + dLng * f
            if (lng > 180) lng -= 360 else if (lng < -180) lng += 360
            return Coordinates(a.latitude + (b.latitude - a.latitude) * f, lng)
        }
    }

    sealed interface Result {
        data class Valid(val route: Route) : Result
        data class Invalid(val reason: String) : Result
    }
}
