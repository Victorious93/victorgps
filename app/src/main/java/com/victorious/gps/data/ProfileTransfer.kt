package com.victorious.gps.data

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Profile export and import as JSON (ROADMAP G3). The file only ever leaves the phone when the user saves it
 * somewhere through the system file picker; nothing is uploaded.
 *
 * ```json
 * {"format":"victorgps-profiles","version":1,
 *  "profiles":[{"name":"Office","latitude":40.7,"longitude":-74.0,"accuracyMeters":5.0,
 *               "altitudeMeters":0.0,"targetPackage":"com.example.app"}]}
 * ```
 */
object ProfileTransfer {
    const val FORMAT = "victorgps-profiles"
    const val VERSION = 1
    const val MIME = "application/json"
    const val MAX_BYTES = 1_000_000
    const val MAX_PROFILES = 1_000

    class FormatException(message: String) : Exception(message)

    fun encode(profiles: List<Profile>): String {
        val arr = JSONArray()
        for (p in profiles) {
            val o = JSONObject()
                .put("name", p.name)
                .put("latitude", p.latitude)
                .put("longitude", p.longitude)
                .put("accuracyMeters", p.accuracyMeters.toDouble())
                .put("altitudeMeters", p.altitudeMeters)
            p.targetPackage?.let { o.put("targetPackage", it) }
            arr.put(o)
        }
        return JSONObject().put("format", FORMAT).put("version", VERSION).put("profiles", arr).toString(2)
    }

    /**
     * Parses an export. Returns the profiles as new rows (id 0); they are validated again on save.
     * Throws [FormatException] for anything that is not a VictorGPS profile file this version can read.
     */
    fun decode(text: String): List<Profile> {
        if (text.length > MAX_BYTES) throw FormatException("File is too large")
        val root = try {
            JSONObject(text)
        } catch (e: JSONException) {
            throw FormatException("Not a JSON file")
        }
        if (root.optString("format") != FORMAT) throw FormatException("Not a VictorGPS profile file")
        val version = root.optInt("version", -1)
        if (version < 1 || version > VERSION) throw FormatException("Unsupported file version $version")
        val arr = root.optJSONArray("profiles") ?: throw FormatException("No profiles in the file")
        if (arr.length() > MAX_PROFILES) throw FormatException("Too many profiles (more than $MAX_PROFILES)")
        val out = ArrayList<Profile>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: throw FormatException("Profile ${i + 1} is not an object")
            if (!o.has("name") || !o.has("latitude") || !o.has("longitude")) {
                throw FormatException("Profile ${i + 1} needs name, latitude and longitude")
            }
            out += Profile(
                name = o.optString("name"),
                latitude = o.optDouble("latitude", Double.NaN),
                longitude = o.optDouble("longitude", Double.NaN),
                accuracyMeters = o.optDouble("accuracyMeters", 5.0).toFloat(),
                altitudeMeters = o.optDouble("altitudeMeters", 0.0).let { if (it.isFinite()) it else 0.0 },
                targetPackage = if (o.isNull("targetPackage")) null else o.optString("targetPackage").takeIf { it.isNotBlank() },
            )
        }
        return out
    }
}

/** Outcome of [ProfileRepository.importAll]. */
data class ImportResult(val added: Int, val skippedExisting: Int, val invalid: Int) {
    fun summary(): String = buildList {
        add("Imported $added")
        if (skippedExisting > 0) add("$skippedExisting skipped (name already used)")
        if (invalid > 0) add("$invalid invalid")
    }.joinToString(", ")
}
