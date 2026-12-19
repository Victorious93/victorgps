package com.victorious.gps.data

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import com.victorious.gps.domain.Place
import com.victorious.gps.domain.PlaceSearch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

/**
 * Place search through the phone's own [Geocoder] (ROADMAP G2). No extra service, account or API key: the lookup
 * goes to whatever geocoder the phone provides, usually Google Play services. Phones without one (for example a
 * ROM with no Google apps) get [Outcome.Unavailable] and keep coordinate search.
 */
class PlaceGeocoder(private val context: Context) {

    sealed interface Outcome {
        data class Found(val places: List<Place>) : Outcome
        data object NothingFound : Outcome
        data object Unavailable : Outcome
        data class Failed(val reason: String) : Outcome
    }

    suspend fun search(query: String): Outcome {
        if (!Geocoder.isPresent()) return Outcome.Unavailable
        val geocoder = Geocoder(context)
        val addresses: List<Address> = try {
            withTimeoutOrNull(TIMEOUT_MS) { lookup(geocoder, query) } ?: return Outcome.Failed("Place search timed out")
        } catch (e: java.io.IOException) {
            return Outcome.Failed("Place search needs a network connection")
        } catch (e: IllegalArgumentException) {
            return Outcome.Failed("Place search could not read that text")
        }
        val places = PlaceSearch.clean(addresses.map { Triple(label(it), it.latitude, it.longitude) })
        return if (places.isEmpty()) Outcome.NothingFound else Outcome.Found(places)
    }

    private suspend fun lookup(geocoder: Geocoder, query: String): List<Address> =
        if (Build.VERSION.SDK_INT >= 33) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocationName(query, PlaceSearch.MAX_RESULTS, object : Geocoder.GeocodeListener {
                    override fun onGeocode(addresses: MutableList<Address>) {
                        if (cont.isActive) cont.resume(addresses)
                    }

                    override fun onError(errorMessage: String?) {
                        if (cont.isActive) cont.resume(emptyList())
                    }
                })
            }
        } else {
            withContext(Dispatchers.IO) {
                @Suppress("DEPRECATION")
                geocoder.getFromLocationName(query, PlaceSearch.MAX_RESULTS) ?: emptyList()
            }
        }

    private fun label(a: Address): String? {
        val line = (0..a.maxAddressLineIndex).mapNotNull { a.getAddressLine(it) }.joinToString(", ")
        if (line.isNotBlank()) return line
        return listOfNotNull(a.featureName, a.locality, a.adminArea, a.countryName).distinct().joinToString(", ")
            .takeIf { it.isNotBlank() }
    }

    companion object {
        const val TIMEOUT_MS = 10_000L
    }
}
