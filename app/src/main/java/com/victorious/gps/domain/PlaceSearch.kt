package com.victorious.gps.domain

/** One geocoder hit, already validated. */
data class Place(val label: String, val coordinates: Coordinates)

/** What the search box holds: coordinates to use as they are, a place name to look up, or something to reject. */
sealed interface SearchInput {
    data class Coords(val coordinates: Coordinates) : SearchInput
    data class PlaceName(val text: String) : SearchInput
    data class Reject(val reason: String) : SearchInput
}

/**
 * Pure rules for the search box (ROADMAP G2). Coordinates win; anything else is a place name for the phone's
 * own geocoder. Kept free of Android so it is unit tested.
 */
object PlaceSearch {
    const val MIN_CHARS = 2
    const val MAX_CHARS = 200
    const val MAX_RESULTS = 5

    private val looksNumeric = Regex("""^[\s(]*-?\d+(?:[.,]\d+)?[\s,;]+-?\d+(?:[.,]\d+)?[\s)]*$""")

    fun classify(raw: String): SearchInput {
        val q = raw.trim()
        if (q.length < MIN_CHARS) return SearchInput.Reject("Type a place or \"lat, lng\"")
        if (q.length > MAX_CHARS) return SearchInput.Reject("Search is too long")
        if (looksNumeric.matches(q)) {
            return when (val r = CoordinateValidator.parseQuery(q)) {
                is CoordinateResult.Valid -> SearchInput.Coords(r.coordinates)
                is CoordinateResult.Invalid -> SearchInput.Reject(r.reason)
            }
        }
        return SearchInput.PlaceName(q)
    }

    /**
     * Turns raw geocoder hits (label, lat, lng) into at most [MAX_RESULTS] places: drops invalid coordinates and
     * hits that land within about 10 m of an earlier one, and falls back to the coordinates when a label is blank.
     */
    fun clean(hits: List<Triple<String?, Double, Double>>): List<Place> {
        val out = mutableListOf<Place>()
        for ((label, lat, lng) in hits) {
            val c = (CoordinateValidator.validate(lat, lng) as? CoordinateResult.Valid)?.coordinates ?: continue
            if (out.any { Route.distanceMeters(it.coordinates, c) < 10.0 }) continue
            val text = label?.trim()?.takeIf { it.isNotEmpty() }?.take(120) ?: "%.5f, %.5f".format(java.util.Locale.US, lat, lng)
            out += Place(text, c)
            if (out.size == MAX_RESULTS) break
        }
        return out
    }
}
