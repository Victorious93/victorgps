package com.victorious.gps

import com.victorious.gps.data.Profile
import com.victorious.gps.data.ProfileTransfer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileTransferTest {
    private val sample = listOf(
        Profile(id = 3, name = "Office", latitude = 40.748817, longitude = -73.985428, accuracyMeters = 12f,
            altitudeMeters = 15.5, targetPackage = "com.example.app", updatedAt = 99),
        Profile(id = 4, name = "Beach", latitude = -33.8908, longitude = 151.2743),
    )

    @Test fun roundTripKeepsFieldsButNotIdsOrTimestamps() {
        val back = ProfileTransfer.decode(ProfileTransfer.encode(sample))
        assertEquals(2, back.size)
        val o = back[0]
        assertEquals("Office", o.name)
        assertEquals(40.748817, o.latitude, 0.0)
        assertEquals(-73.985428, o.longitude, 0.0)
        assertEquals(12f, o.accuracyMeters, 0f)
        assertEquals(15.5, o.altitudeMeters, 0.0)
        assertEquals("com.example.app", o.targetPackage)
        assertEquals(0L, o.id)
        assertEquals(0L, o.updatedAt)
        assertNull(back[1].targetPackage)
        assertEquals(5f, back[1].accuracyMeters, 0f)
    }

    @Test fun exportNamesItsFormat() {
        val json = ProfileTransfer.encode(sample)
        assertTrue(json.contains("\"format\": \"victorgps-profiles\""))
        assertTrue(json.contains("\"version\": 1"))
    }

    @Test fun missingOptionalFieldsGetDefaults() {
        val p = ProfileTransfer.decode(
            """{"format":"victorgps-profiles","version":1,"profiles":[{"name":"A","latitude":1,"longitude":2,"targetPackage":null}]}"""
        ).single()
        assertEquals(5f, p.accuracyMeters, 0f)
        assertEquals(0.0, p.altitudeMeters, 0.0)
        assertNull(p.targetPackage)
    }

    @Test fun rejectsWhatIsNotAVictorGpsExport() {
        val bad = listOf(
            "not json",
            "[]",
            """{"format":"something-else","version":1,"profiles":[]}""",
            """{"format":"victorgps-profiles","version":2,"profiles":[]}""",
            """{"format":"victorgps-profiles","version":0,"profiles":[]}""",
            """{"format":"victorgps-profiles","version":1}""",
            """{"format":"victorgps-profiles","version":1,"profiles":[{"name":"A","latitude":1}]}""",
            """{"format":"victorgps-profiles","version":1,"profiles":[42]}""",
            "x".repeat(ProfileTransfer.MAX_BYTES + 1),
        )
        for (b in bad) assertThrows(b.take(60), ProfileTransfer.FormatException::class.java) { ProfileTransfer.decode(b) }
    }

    @Test fun rejectsTooManyProfiles() {
        val one = """{"name":"A","latitude":1,"longitude":2}"""
        val many = List(ProfileTransfer.MAX_PROFILES + 1) { one }.joinToString(",")
        val text = """{"format":"victorgps-profiles","version":1,"profiles":[$many]}"""
        assertThrows(ProfileTransfer.FormatException::class.java) { ProfileTransfer.decode(text) }
    }

    @Test fun badCoordinatesDecodeButAreLeftForValidation() {
        // Decoding is about the file; the repository's normalize() rejects the values on import.
        val p = ProfileTransfer.decode(
            """{"format":"victorgps-profiles","version":1,"profiles":[{"name":"A","latitude":"north","longitude":2}]}"""
        ).single()
        assertTrue(p.latitude.isNaN())
    }
}
