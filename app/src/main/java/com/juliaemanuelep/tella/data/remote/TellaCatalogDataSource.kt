package com.juliaemanuelep.tella.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class CatalogItem(
    val id: Int,
    val name: String,
    val year: Int,
    val genres: String,
    val posterUrl: String,
    val summary: String,
    val type: String,
    val source: String,
    val format: String = ""
)

class TellaCatalogDataSource {
    suspend fun searchSeries(query: String): List<CatalogItem> = withContext(Dispatchers.IO) {
        require(query.isNotBlank())
        val array = JSONArray(getJson("https://api.tvmaze.com/search/shows?q=${encode(query)}"))
        buildList {
            for (i in 0 until array.length()) {
                val show = array.optJSONObject(i)?.optJSONObject("show") ?: continue
                val image = show.optJSONObject("image")
                val genres = show.optJSONArray("genres") ?: JSONArray()
                val poster = image?.optString("medium").orEmpty().ifBlank { image?.optString("original").orEmpty() }
                add(CatalogItem(
                    id = show.optInt("id"),
                    name = show.optString("name"),
                    year = show.optString("premiered").take(4).toIntOrNull() ?: 0,
                    genres = (0 until genres.length()).map { genres.optString(it) }.joinToString(", "),
                    posterUrl = poster,
                    summary = cleanSummary(show.optString("summary")),
                    type = "series",
                    source = "tvmaze",
                    format = show.optString("type")
                ))
            }
        }
    }

    suspend fun searchMovies(query: String, apiKey: String): List<CatalogItem> = withContext(Dispatchers.IO) {
        require(query.isNotBlank())
        require(apiKey.isNotBlank()) { "Chave do TMDB não configurada." }
        val url = "https://api.themoviedb.org/3/search/movie?api_key=${encode(apiKey)}&language=pt-BR&query=${encode(query)}&include_adult=false"
        val results = JSONObject(getJson(url)).optJSONArray("results") ?: JSONArray()
        buildList {
            for (i in 0 until results.length()) {
                val item = results.optJSONObject(i) ?: continue
                val poster = item.optString("poster_path")
                add(CatalogItem(
                    id = item.optInt("id"),
                    name = item.optString("title"),
                    year = item.optString("release_date").take(4).toIntOrNull() ?: 0,
                    genres = genreNames(item.optJSONArray("genre_ids")),
                    posterUrl = if (poster.isBlank() || poster == "null") "" else "https://image.tmdb.org/t/p/w500$poster",
                    summary = item.optString("overview"),
                    type = "movie",
                    source = "tmdb"
                ))
            }
        }
    }

    suspend fun getSeriesEpisodes(showId: Int): List<CatalogEpisode> = withContext(Dispatchers.IO) {
        require(showId > 0)
        val array = JSONArray(getJson("https://api.tvmaze.com/shows/$showId/episodes?specials=0"))
        buildList {
            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val season = item.optInt("season")
                val number = item.optInt("number")
                if (season <= 0 || number <= 0 || item.optString("type", "regular") != "regular") continue
                add(CatalogEpisode(
                    season, number, item.optString("name"),
                    cleanSummary(item.optString("summary")),
                    item.optString("airdate"), item.optInt("runtime")
                ))
            }
        }.sortedWith(compareBy<CatalogEpisode> { it.season }.thenBy { it.number })
    }

    suspend fun getSimilarSeries(showId: Int): List<CatalogItem> = withContext(Dispatchers.IO) {
        require(showId > 0)
        val array = JSONArray(getJson("https://api.tvmaze.com/shows/$showId/similar"))
        buildList {
            for (i in 0 until minOf(array.length(), 30)) {
                val item = array.optJSONObject(i) ?: continue
                val image = item.optJSONObject("image")
                val poster = image?.optString("original").orEmpty().ifBlank { image?.optString("medium").orEmpty() }
                if (poster.isBlank()) continue
                val genres = item.optJSONArray("genres") ?: JSONArray()
                add(CatalogItem(
                    item.optInt("id"), item.optString("name"),
                    item.optString("premiered").take(4).toIntOrNull() ?: 0,
                    (0 until genres.length()).map { genres.optString(it) }.joinToString(", "),
                    poster, cleanSummary(item.optString("summary")), "series", "tvmaze", item.optString("type")
                ))
            }
        }
    }

    private fun getJson(url: String): String {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 12000
        connection.readTimeout = 15000
        connection.requestMethod = "GET"
        return try {
            val code = connection.responseCode
            if (code !in 200..299) throw IllegalStateException("Catálogo respondeu com HTTP $code.")
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    private fun cleanSummary(value: String): String =
        value.replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim()

    private fun genreNames(ids: JSONArray?): String {
        val names = mapOf(
            28 to "Ação", 12 to "Aventura", 16 to "Animação", 35 to "Comédia", 80 to "Crime",
            99 to "Documentário", 18 to "Drama", 10751 to "Família", 14 to "Fantasia",
            36 to "História", 27 to "Terror", 10402 to "Música", 9648 to "Mistério",
            10749 to "Romance", 878 to "Ficção científica", 10770 to "Cinema TV",
            53 to "Suspense", 10752 to "Guerra", 37 to "Faroeste"
        )
        return ids?.let { array ->
            (0 until array.length()).mapNotNull { names[array.optInt(it)] }.distinct().joinToString(", ")
        }.orEmpty()
    }
}

data class CatalogEpisode(
    val season: Int,
    val number: Int,
    val name: String,
    val summary: String,
    val airDate: String,
    val runtime: Int
)
