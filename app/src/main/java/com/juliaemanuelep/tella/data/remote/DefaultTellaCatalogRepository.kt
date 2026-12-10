package com.juliaemanuelep.tella.data.remote

import com.juliaemanuelep.tella.domain.repository.TellaCatalogRepository

class DefaultTellaCatalogRepository(
    private val source: TellaCatalogDataSource = TellaCatalogDataSource()
) : TellaCatalogRepository {
    override suspend fun searchSeries(query: String) = source.searchSeries(query)
    override suspend fun searchMovies(query: String, apiKey: String) = source.searchMovies(query, apiKey)
    override suspend fun getSeriesEpisodes(showId: Int) = source.getSeriesEpisodes(showId)
    override suspend fun getSimilarSeries(showId: Int) = source.getSimilarSeries(showId)
}
