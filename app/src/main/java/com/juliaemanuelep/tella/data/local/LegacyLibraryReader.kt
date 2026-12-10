package com.juliaemanuelep.tella.data.local

import android.content.Context
import com.juliaemanuelep.tella.domain.library.ensureUniqueTitleIds
import com.juliaemanuelep.tella.domain.model.TellaTitle
import org.json.JSONArray

/**
 * Leitor estritamente somente-leitura do armazenamento TELLA anterior.
 * Não cria títulos de exemplo, não corrige o arquivo original e não grava preferências.
 */
sealed interface LegacyLibraryReadResult {
    data class Found(val titles: List<TellaTitle>, val source: Source) : LegacyLibraryReadResult
    data object NotFound : LegacyLibraryReadResult
    data class Corrupt(val originalJson: String?, val recoveryJson: String?) : LegacyLibraryReadResult
    enum class Source { PRIMARY, RECOVERY }
}

class LegacyLibraryReader(private val context: Context) {
    fun read(): LegacyLibraryReadResult {
        val prefs = context.getSharedPreferences("tella_library", Context.MODE_PRIVATE)
        val primary = prefs.getString("titles", null)
        if (!primary.isNullOrBlank()) {
            parse(primary)?.let { return LegacyLibraryReadResult.Found(it, LegacyLibraryReadResult.Source.PRIMARY) }
        }

        val recovery = prefs.getString("titles_recovery", null)
        if (!recovery.isNullOrBlank()) {
            parse(recovery)?.let { return LegacyLibraryReadResult.Found(it, LegacyLibraryReadResult.Source.RECOVERY) }
        }
        return if (primary.isNullOrBlank() && recovery.isNullOrBlank()) {
            LegacyLibraryReadResult.NotFound
        } else {
            LegacyLibraryReadResult.Corrupt(primary, recovery)
        }
    }

    private fun parse(raw: String): List<TellaTitle>? = runCatching {
        val array = JSONArray(raw)
        require(array.length() <= 10000)
        val titles = buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val name = item.optString("name").trim()
                val type = item.optString("type", TellaTitle.TYPE_SERIES)
                require(name.isNotBlank())
                require(type == TellaTitle.TYPE_SERIES || type == TellaTitle.TYPE_MOVIE)
                add(TellaTitle(
                    id = item.optInt("id", index + 1),
                    name = name,
                    year = item.optInt("year"),
                    genre = item.optString("genre"),
                    type = type,
                    status = item.optString("status", TellaTitle.STATUS_PLANNED),
                    season = item.optInt("season", 1).coerceAtLeast(1),
                    episode = item.optInt("episode", 1).coerceAtLeast(1),
                    pending = item.optInt("pending").coerceAtLeast(0),
                    watched = item.optInt("watched").coerceAtLeast(0),
                    rating = item.optInt("rating").coerceIn(0, 5),
                    posterUrl = item.optString("posterUrl"),
                    summary = item.optString("summary"),
                    catalogId = item.optInt("catalogId"),
                    catalogSource = item.optString("catalogSource"),
                    lastWatchedAt = item.optLong("lastWatchedAt"),
                    favorite = item.optBoolean("favorite", false),
                    watchedMinutes = item.optInt("watchedMinutes", 0).coerceAtLeast(0)
                ))
            }
        }
        ensureUniqueTitleIds(titles)
    }.getOrNull()
}
