package com.juliaemanuelep.tella.domain.model

data class TellaTitle(
    val id: Int,
    val name: String,
    val year: Int,
    val genre: String,
    val type: String,
    val status: String,
    val season: Int = 1,
    val episode: Int = 1,
    val pending: Int = 0,
    val watched: Int = 0,
    val rating: Int = 0,
    val posterUrl: String = "",
    val summary: String = "",
    val catalogId: Int = 0,
    val catalogSource: String = "",
    val lastWatchedAt: Long = 0L,
    val favorite: Boolean = false,
    val watchedMinutes: Int = 0
) {
    val isSeries: Boolean get() = type == TYPE_SERIES
    val isMovie: Boolean get() = type == TYPE_MOVIE

    companion object {
        const val TYPE_SERIES = "series"
        const val TYPE_MOVIE = "movie"
        const val STATUS_PLANNED = "planned"
        const val STATUS_WATCHING = "watching"
        const val STATUS_PAUSED = "paused"
        const val STATUS_COMPLETED = "completed"
    }
}

data class TellaEpisode(
    val season: Int,
    val number: Int,
    val name: String,
    val summary: String = "",
    val airDate: String = "",
    val runtime: Int = 0
)

data class TellaLibraryStats(
    val seriesCount: Int,
    val movieCount: Int,
    val watchedEpisodes: Int,
    val watchedMinutes: Int,
    val pendingEpisodes: Int,
    val completedMovies: Int,
    val completedSeries: Int,
    val watchingSeries: Int,
    val pausedSeries: Int,
    val plannedSeries: Int,
    val ratedCount: Int,
    val averageRating: Double,
    val estimatedHours: Int,
    val finishedCount: Int,
    val completionPercent: Int,
    val genres: List<Pair<String, Int>>
)
