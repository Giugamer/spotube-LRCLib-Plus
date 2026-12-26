package fr.giugamer.spotube_plugin_lrclibplus.plugin_apis.lyrics

import fr.giugamer.spotube_plugin_lrclibplus.core.Lrclibplus
import kotlin.math.abs
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.spotube.plugin_interfaces.host_apis.HttpMethod
import org.spotube.plugin_interfaces.plugin_apis.lyrics.LrcParser
import org.spotube.plugin_interfaces.plugin_apis.lyrics.LyricsAPI
import org.spotube.plugin_interfaces.plugin_apis.lyrics.LyricsResponse
import org.spotube.plugin_interfaces.plugin_apis.metadata.track.MetadataTrack

@Serializable
private data class Entry(
    val duration: Double? = null,
    val plainLyrics: String? = null,
    val syncedLyrics: String? = null)

private val json = Json { ignoreUnknownKeys = true }

private external fun encodeURIComponent(value: String): String

class RealLyricsAPI(private val client: Lrclibplus) : LyricsAPI {

    private suspend fun fetch(path: String, params: List<Pair<String, String>>): String? {
        val query = params.joinToString("&") { (key, value) -> "$key=${encodeURIComponent(value)}" }
        val response = client.httpClientAPI.request(
            HttpMethod.Get,
            "https://lrclib.net/api/$path?$query",
            mapOf("User-Agent" to "LRCLib Plus for Spotube (https://github.com/Giugamer)"),
            null)
        return response.body.takeIf { response.statusCode in 200..299 }
    }

    override suspend fun getLyrics(track: MetadataTrack): LyricsResponse? {
        val artist = track.artists.firstOrNull()?.name ?: return null
        val seconds = track.durationMs / 1000.0
        val names = listOf("track_name" to track.title, "artist_name" to artist)

        val exactParams = names +
            listOfNotNull(track.album?.let { "album_name" to it.title }) +
            if (track.durationMs > 0) listOf("duration" to (track.durationMs / 1000).toString())
            else emptyList()

        val entry = fetch("get", exactParams)?.let { json.decodeFromString<Entry>(it) }
            ?: fetch("search", names)
                ?.let { json.decodeFromString<List<Entry>>(it) }
                ?.filter { it.duration != null && (seconds <= 0 || abs(it.duration - seconds) <= 10.0) }
                ?.filter { !it.syncedLyrics.isNullOrBlank() || !it.plainLyrics.isNullOrBlank() }
                ?.minWithOrNull(
                    compareBy<Entry> { it.syncedLyrics.isNullOrBlank() }
                        .thenBy { abs((it.duration ?: 0.0) - seconds) })
            ?: return null

        return LyricsResponse(
            syncedLyrics = entry.syncedLyrics?.let(LrcParser::parse)?.takeIf { it.isNotEmpty() },
            plainLyrics = entry.plainLyrics)
    }
}
