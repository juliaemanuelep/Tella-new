package com.juliaemanuelep.tella.data.local

import com.juliaemanuelep.tella.domain.library.ensureUniqueTitleIds
import com.juliaemanuelep.tella.domain.model.TellaTitle
import org.json.JSONArray
import org.json.JSONObject

object TellaBackupCodec {
    fun encode(titles: List<TellaTitle>): String {
        val items = JSONArray()
        titles.forEach { title ->
            items.put(JSONObject().apply {
                put("id", title.id); put("name", title.name); put("year", title.year)
                put("genre", title.genre); put("type", title.type); put("status", title.status)
                put("season", title.season); put("episode", title.episode); put("pending", title.pending)
                put("watched", title.watched); put("rating", title.rating); put("posterUrl", title.posterUrl)
                put("summary", title.summary); put("catalogId", title.catalogId); put("catalogSource", title.catalogSource)
                put("lastWatchedAt", title.lastWatchedAt); put("favorite", title.favorite)
                put("watchedMinutes", title.watchedMinutes)
            })
        }
        return JSONObject().apply {
            put("app", "TELLA")
            put("backupVersion", 1)
            put("createdAt", System.currentTimeMillis())
            put("titles", items)
        }.toString(2)
    }

    fun decode(json: String): List<TellaTitle> {
        val root = JSONObject(json)
        require(root.optString("app") == "TELLA") { "Arquivo não pertence ao TELLA." }
        require(root.optInt("backupVersion") == 1) { "Versão de backup não suportada." }
        val array = root.optJSONArray("titles") ?: throw IllegalArgumentException("Biblioteca ausente.")
        require(array.length() <= 10000) { "Limite de títulos excedido." }
        val result = buildList {
            for (index in 0 until array.length()) {
                val item = array.getJSONObject(index)
                val name = item.optString("name").trim()
                val type = item.optString("type", TellaTitle.TYPE_SERIES)
                require(name.isNotBlank() && (type == TellaTitle.TYPE_SERIES || type == TellaTitle.TYPE_MOVIE))
                add(TellaTitle(
                    id = item.optInt("id", index + 1), name = name, year = item.optInt("year"),
                    genre = item.optString("genre"), type = type,
                    status = item.optString("status", TellaTitle.STATUS_PLANNED),
                    season = item.optInt("season", 1).coerceAtLeast(1),
                    episode = item.optInt("episode", 1).coerceAtLeast(1),
                    pending = item.optInt("pending").coerceAtLeast(0),
                    watched = item.optInt("watched").coerceAtLeast(0),
                    rating = item.optInt("rating").coerceIn(0, 5),
                    posterUrl = item.optString("posterUrl"), summary = item.optString("summary"),
                    catalogId = item.optInt("catalogId"), catalogSource = item.optString("catalogSource"),
                    lastWatchedAt = item.optLong("lastWatchedAt"), favorite = item.optBoolean("favorite", false),
                    watchedMinutes = item.optInt("watchedMinutes", 0).coerceAtLeast(0)
                ))
            }
        }
        return ensureUniqueTitleIds(result)
    }
}
