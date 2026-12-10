package com.juliaemanuelep.tella.domain.repository

import com.juliaemanuelep.tella.data.remote.CatalogEpisode
import com.juliaemanuelep.tella.data.remote.CatalogItem

interface TellaCatalogRepository {
    suspend fun searchSeries(query: String): List<CatalogItem>
    suspend fun searchMovies(query: String, apiKey: String): List<CatalogItem>
    suspend fun getSeriesEpisodes(showId: Int): List<CatalogEpisode>
    suspend fun getSimilarSeries(showId: Int): List<CatalogItem>
}
