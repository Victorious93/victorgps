package com.victorious.gps.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.victorious.gps.data.Prefs
import com.victorious.gps.data.Profile
import com.victorious.gps.data.ProfileRepository
import com.victorious.gps.data.ProfileValidationException
import com.victorious.gps.mock.MockLocationController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import com.victorious.gps.data.ProfileTransfer
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repo: ProfileRepository,
    val prefs: Prefs,
    val controller: MockLocationController,
) : ViewModel() {
    val profiles: StateFlow<List<Profile>> =
        repo.observeProfiles().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val message = MutableStateFlow<String?>(null)

    fun save(profile: Profile, onDone: () -> Unit = {}) = viewModelScope.launch {
        try {
            repo.save(profile); message.value = "Saved \"${profile.name.trim()}\""; onDone()
        } catch (e: ProfileValidationException) {
            message.value = e.message
        }
    }

    fun delete(profile: Profile) = viewModelScope.launch { repo.delete(profile) }

    /** Writes every profile as JSON to [open]'s stream (from the system "save as" picker). */
    fun exportTo(open: () -> OutputStream?) = viewModelScope.launch {
        try {
            val list = repo.all()
            val json = ProfileTransfer.encode(list)
            withContext(Dispatchers.IO) {
                (open() ?: throw IOException("Could not open the file")).use { it.write(json.toByteArray(Charsets.UTF_8)) }
            }
            message.value = "Exported ${list.size} profile${if (list.size == 1) "" else "s"}"
        } catch (e: IOException) {
            message.value = "Export failed: ${e.message}"
        }
    }

    /** Reads a JSON export from [open]'s stream (from the system file picker) and adds its profiles. */
    fun importFrom(open: () -> InputStream?) = viewModelScope.launch {
        try {
            val text = withContext(Dispatchers.IO) {
                (open() ?: throw IOException("Could not open the file")).use { input ->
                    val bytes = input.readNBytesCompat(ProfileTransfer.MAX_BYTES + 1)
                    if (bytes.size > ProfileTransfer.MAX_BYTES) throw ProfileTransfer.FormatException("File is too large")
                    String(bytes, Charsets.UTF_8)
                }
            }
            message.value = repo.importAll(ProfileTransfer.decode(text)).summary()
        } catch (e: ProfileTransfer.FormatException) {
            message.value = "Import failed: ${e.message}"
        } catch (e: IOException) {
            message.value = "Import failed: ${e.message}"
        }
    }
}

/** Reads at most [limit] bytes (InputStream.readNBytes needs API 33). */
private fun InputStream.readNBytesCompat(limit: Int): ByteArray {
    val out = ByteArrayOutputStream()
    val buf = ByteArray(8192)
    while (out.size() < limit) {
        val n = read(buf, 0, minOf(buf.size, limit - out.size()))
        if (n < 0) break
        out.write(buf, 0, n)
    }
    return out.toByteArray()
}
