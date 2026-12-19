package com.victorious.gps

import com.victorious.gps.domain.Coordinates
import com.victorious.gps.domain.PlaceSearch
import com.victorious.gps.domain.SearchInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlaceSearchTest {

    @Test
    fun coordinatesStayCoordinates() {
        val r = PlaceSearch.classify(" 40.7128, -74.0060 ")
        assertEquals(SearchInput.Coords(Coordinates(40.7128, -74.006)), r)
    }

    @Test
    fun outOfRangeCoordinatesAreRejectedNotGeocoded() {
        assertTrue(PlaceSearch.classify("95, 10") is SearchInput.Reject)
    }

    @Test
    fun wordsAreAPlaceName() {
        assertEquals(SearchInput.PlaceName("Times Square"), PlaceSearch.classify("  Times Square "))
        assertEquals(SearchInput.PlaceName("10 Downing St"), PlaceSearch.classify("10 Downing St"))
    }

    @Test
    fun tooShortOrTooLongIsRejected() {
        assertTrue(PlaceSearch.classify("a") is SearchInput.Reject)
        assertTrue(PlaceSearch.classify("x".repeat(PlaceSearch.MAX_CHARS + 1)) is SearchInput.Reject)
    }

    @Test
    fun cleanDropsInvalidAndNearDuplicates() {
        val out = PlaceSearch.clean(
            listOf(
                Triple("A", 40.0, -74.0),
                Triple("A again", 40.00001, -74.00001),
                Triple("Bad", 120.0, 0.0),
                Triple(null, 41.0, -73.0),
            )
        )
        assertEquals(listOf("A", "41.00000, -73.00000"), out.map { it.label })
    }

    @Test
    fun cleanKeepsAtMostFive() {
        val hits = (0 until 9).map { Triple("P$it", 10.0 + it, 10.0) }
        assertEquals(PlaceSearch.MAX_RESULTS, PlaceSearch.clean(hits).size)
    }
}
