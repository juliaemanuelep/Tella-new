package com.juliaemanuelep.tella.data.local

import android.content.Context
import com.juliaemanuelep.tella.domain.model.TellaTitle
import org.json.JSONArray
import org.json.JSONObject

/**
 * Acesso explícito ao formato SharedPreferences legado.
 * A gravação só é permitida quando a cópia principal atual é válida ou ainda não existe.
 */
class TellaLocalLibraryDataSource(context: Context) {
    private val appContext = context.applicationContext
    private val reader = LegacyLibraryReader(appContext)

    fun read(): LegacyLibraryReadResult = reader.read()

    @Synchronized
    fun write(titles: List<TellaTitle>) {
        require(titles.size <= 10000) { "Limite de títulos excedido." }
        require(titles.all { it.name.isNotBlank() && (it.isSeries || it.isMovie) }) {
            "A biblioteca contém registros inválidos."
        }

        val prefs = appContext.getSharedPreferences("tella_library", Context.MODE_PRIVATE)
        val current = prefs.getString("titles", null)
        when (val state = reader.read()) {
            is LegacyLibraryReadResult.Corrupt ->
                throw IllegalStateException("Biblioteca e recuperação estão corrompidas. A gravação foi bloqueada.")
            is LegacyLibraryReadResult.Found -> {
                if (state.source != LegacyLibraryReadResult.Source.PRIMARY || current.isNullOrBlank()) {
                    throw IllegalStateException("A cópia principal não está validada. A gravação foi bloqueada.")
                }
            }
            LegacyLibraryReadResult.NotFound -> {
                if (!current.isNullOrBlank()) {
                    throw IllegalStateException("Não foi possível validar os dados existentes.")
                }
            }
        }

        val array = JSONArray()
        titles.forEach { title ->
            array.put(JSONObject().apply {
                put("id", title.id); put("name", title.name); put("year", title.year)
                put("genre", title.genre); put("type", title.type); put("status", title.status)
                put("season", title.season); put("episode", title.episode); put("pending", title.pending)
                put("watched", title.watched); put("rating", title.rating); put("posterUrl", title.posterUrl)
                put("summary", title.summary); put("catalogId", title.catalogId); put("catalogSource", title.catalogSource)
                put("lastWatchedAt", title.lastWatchedAt); put("favorite", title.favorite)
                put("watchedMinutes", title.watchedMinutes)
            })
        }

        val editor = prefs.edit()
        if (!current.isNullOrBlank()) editor.putString("titles_recovery", current)
        editor.putString("titles", array.toString())
        check(editor.commit()) { "Não foi possível salvar a biblioteca." }
    }
}
