package education.mahmoud.quranyapp.feature.integration

import java.net.URI

/**
 * Parses `qurany://` deep links into typed destinations. Kept free of Android types for tests.
 */
object DeepLinkParser {

    const val SCHEME = "qurany"
    const val HOST_AYAH = "ayah"
    const val HOST_SURAH = "surah"
    const val HOST_SEARCH = "search"
    const val HOST_CONTINUE = "continue-reading"
    const val HOST_LISTEN = "listen"
    const val QUERY_SEARCH = "q"
    const val QUERY_RECITER = "reciter"

    sealed class Destination {
        data class OpenAyah(val surah: Int, val ayah: Int) : Destination()
        data class OpenSurah(val surah: Int) : Destination()
        data class Search(val query: String) : Destination()
        data object ContinueReading : Destination()
        data class PlayRecitation(val surah: Int, val reciterId: String?) : Destination()
        data object Unrecognized : Destination()
    }

    fun parse(uriString: String?): Destination {
        if (uriString.isNullOrBlank()) return Destination.Unrecognized
        val uri = runCatching { URI(uriString.trim()) }.getOrNull() ?: return Destination.Unrecognized
        if (uri.scheme?.lowercase() != SCHEME) return Destination.Unrecognized
        return when (uri.host?.lowercase()) {
            HOST_AYAH -> parseAyahPath(uri.path)
            HOST_SURAH -> parseSurahPath(uri.path)
            HOST_SEARCH -> parseSearch(uri)
            HOST_CONTINUE -> Destination.ContinueReading
            HOST_LISTEN -> parseListen(uri)
            else -> Destination.Unrecognized
        }
    }

    private fun parseAyahPath(path: String?): Destination {
        val parts = pathSegments(path)
        val surah = parts.getOrNull(0)?.toIntOrNull() ?: return Destination.Unrecognized
        val ayah = parts.getOrNull(1)?.toIntOrNull() ?: return Destination.Unrecognized
        return Destination.OpenAyah(surah, ayah)
    }

    private fun parseSurahPath(path: String?): Destination {
        val surah = pathSegments(path).firstOrNull()?.toIntOrNull() ?: return Destination.Unrecognized
        return Destination.OpenSurah(surah)
    }

    private fun parseSearch(uri: URI): Destination {
        val raw = queryValue(uri, QUERY_SEARCH) ?: return Destination.Unrecognized
        val query = raw.trim()
        if (query.isEmpty()) return Destination.Unrecognized
        return Destination.Search(query)
    }

    private fun parseListen(uri: URI): Destination {
        val surah = pathSegments(uri.path).firstOrNull()?.toIntOrNull() ?: return Destination.Unrecognized
        val reciter = queryValue(uri, QUERY_RECITER)?.trim()?.takeIf { it.isNotEmpty() }
        return Destination.PlayRecitation(surah, reciter)
    }

    private fun pathSegments(path: String?): List<String> =
        path.orEmpty().trim('/').split('/').filter { it.isNotEmpty() }

    private fun queryValue(uri: URI, key: String): String? {
        val query = uri.rawQuery ?: return null
        return query.split('&')
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx < 0) null else pair.substring(0, idx) to pair.substring(idx + 1)
            }
            .firstOrNull { (name, _) -> name.equals(key, ignoreCase = true) }
            ?.second
            ?.let { java.net.URLDecoder.decode(it, Charsets.UTF_8.name()) }
    }
}