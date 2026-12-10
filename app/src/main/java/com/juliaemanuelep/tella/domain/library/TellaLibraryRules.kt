package com.juliaemanuelep.tella.domain.library

import com.juliaemanuelep.tella.domain.model.TellaEpisode
import com.juliaemanuelep.tella.domain.model.TellaLibraryStats
import com.juliaemanuelep.tella.domain.model.TellaTitle

fun ensureUniqueTitleIds(titles: List<TellaTitle>): List<TellaTitle> {
    val usedIds = mutableSetOf<Int>()
    var nextId = (titles.map { it.id }.filter { it > 0 }.maxOrNull() ?: 0) + 1
    return titles.map { title ->
        if (title.id > 0 && usedIds.add(title.id)) title
        else {
            while (!usedIds.add(nextId)) nextId++
            title.copy(id = nextId++)
        }
    }
}

fun advanceSeriesEpisode(title: TellaTitle, seasonEpisodeCounts: Map<Int, Int> = emptyMap()): TellaTitle {
    if (!title.isSeries || title.status == TellaTitle.STATUS_COMPLETED) return title
    if (title.catalogId > 0 && seasonEpisodeCounts.isEmpty()) return title

    val currentSeason = title.season.coerceAtLeast(1)
    val currentEpisode = title.episode.coerceAtLeast(1)
    val seasonCount = seasonEpisodeCounts[currentSeason]
    val nextSeason = if (seasonCount != null && currentEpisode >= seasonCount) {
        seasonEpisodeCounts.keys.filter { it > currentSeason }.minOrNull()
    } else currentSeason
    val isFinalEpisode = seasonCount != null && currentEpisode >= seasonCount && nextSeason == null

    return title.copy(
        season = if (isFinalEpisode) currentSeason else (nextSeason ?: currentSeason),
        episode = if (isFinalEpisode) currentEpisode else if (nextSeason != null && nextSeason > currentSeason) 1 else currentEpisode + 1,
        status = if (isFinalEpisode) TellaTitle.STATUS_COMPLETED else TellaTitle.STATUS_WATCHING,
        watched = title.watched.coerceAtLeast(0) + 1,
        pending = (title.pending - 1).coerceAtLeast(0),
        lastWatchedAt = System.currentTimeMillis()
    )
}

fun markSeasonWatched(title: TellaTitle, targetSeason: Int, seasonEpisodeCounts: Map<Int, Int>): TellaTitle {
    if (!title.isSeries || title.status == TellaTitle.STATUS_COMPLETED || seasonEpisodeCounts.isEmpty()) return title
    val currentSeason = title.season.coerceAtLeast(1)
    val currentEpisode = title.episode.coerceAtLeast(1)
    if (targetSeason < currentSeason) return title
    val currentSeasonCount = seasonEpisodeCounts[currentSeason] ?: return title
    val targetSeasonCount = seasonEpisodeCounts[targetSeason] ?: return title
    if (currentEpisode > currentSeasonCount) return title

    val episodesToMark = seasonEpisodeCounts.filterKeys { it in currentSeason..targetSeason }.values.sum() - (currentEpisode - 1)
    if (episodesToMark <= 0) return title
    val nextSeason = seasonEpisodeCounts.keys.filter { it > targetSeason }.minOrNull()
    val isFinalSeason = nextSeason == null

    return title.copy(
        season = if (isFinalSeason) targetSeason else nextSeason,
        episode = if (isFinalSeason) targetSeasonCount else 1,
        status = if (isFinalSeason) TellaTitle.STATUS_COMPLETED else TellaTitle.STATUS_WATCHING,
        watched = title.watched.coerceAtLeast(0) + episodesToMark,
        pending = (title.pending - episodesToMark).coerceAtLeast(0),
        lastWatchedAt = System.currentTimeMillis()
    )
}

fun calculateWatchedRuntimeMinutes(watchedCount: Int, episodes: List<TellaEpisode>): Int {
    if (watchedCount <= 0) return 0
    return episodes.sortedWith(compareBy<TellaEpisode> { it.season }.thenBy { it.number })
        .take(watchedCount).sumOf { it.runtime.coerceAtLeast(0) }
}

fun syncWatchedRuntime(title: TellaTitle, episodes: List<TellaEpisode>): TellaTitle {
    if (!title.isSeries || episodes.isEmpty()) return title
    val minutes = calculateWatchedRuntimeMinutes(title.watched, episodes)
    return if (minutes == title.watchedMinutes) title else title.copy(watchedMinutes = minutes)
}

fun calculateLibraryStats(titles: List<TellaTitle>): TellaLibraryStats {
    val series = titles.filter { it.isSeries }
    val movies = titles.filter { it.isMovie }
    val rated = titles.filter { it.rating in 1..5 }
    val genres = titles.filter { it.genre.isNotBlank() }
        .flatMap { it.genre.split(",").map(String::trim).filter(String::isNotBlank) }
        .groupingBy { it }.eachCount().toList().sortedByDescending { it.second }.take(6)
    val completedMovies = movies.count { it.status == TellaTitle.STATUS_COMPLETED }
    val completedSeries = series.count { it.status == TellaTitle.STATUS_COMPLETED }
    val finished = completedMovies + completedSeries
    val watchedMinutes = series.sumOf { it.watchedMinutes.coerceAtLeast(0) }

    return TellaLibraryStats(
        seriesCount = series.size,
        movieCount = movies.size,
        watchedEpisodes = series.sumOf { it.watched.coerceAtLeast(0) },
        watchedMinutes = watchedMinutes,
        pendingEpisodes = series.sumOf { it.pending.coerceAtLeast(0) },
        completedMovies = completedMovies,
        completedSeries = completedSeries,
        watchingSeries = series.count { it.status == TellaTitle.STATUS_WATCHING },
        pausedSeries = series.count { it.status == TellaTitle.STATUS_PAUSED },
        plannedSeries = series.count { it.status == TellaTitle.STATUS_PLANNED },
        ratedCount = rated.size,
        averageRating = if (rated.isEmpty()) 0.0 else rated.map { it.rating }.average(),
        estimatedHours = watchedMinutes / 60,
        finishedCount = finished,
        completionPercent = if (titles.isEmpty()) 0 else finished * 100 / titles.size,
        genres = genres
    )
}

fun isTitleAlreadyInLibrary(existingTitles: List<TellaTitle>, candidate: TellaTitle): Boolean {
    fun normalize(value: String) = value.trim().lowercase().replace(Regex("\\s+"), " ")
    return existingTitles.any { existing ->
        if (existing.type != candidate.type) false
        else if (candidate.catalogId > 0 && existing.catalogId == candidate.catalogId) {
            existing.catalogSource.equals(candidate.catalogSource, ignoreCase = true) ||
                (candidate.catalogSource.equals("tvmaze", ignoreCase = true) && existing.catalogSource.isBlank())
        } else normalize(existing.name) == normalize(candidate.name) && existing.year == candidate.year
    }
}

fun mergeTitleLibraries(local: List<TellaTitle>, cloud: List<TellaTitle>): List<TellaTitle> {
    fun identity(title: TellaTitle): String =
        if (title.catalogId > 0 && title.catalogSource.isNotBlank()) {
            "${title.type}:catalog:${title.catalogSource.lowercase()}:${title.catalogId}"
        } else {
            "${title.type}:name:${title.name.trim().lowercase().replace(Regex("\\s+"), " ")}:${title.year}"
        }
    fun compareProgress(a: TellaTitle, b: TellaTitle): Int {
        val watched = a.watched.compareTo(b.watched)
        if (watched != 0) return watched
        val season = a.season.compareTo(b.season)
        if (season != 0) return season
        return a.episode.compareTo(b.episode)
    }

    val merged = linkedMapOf<String, TellaTitle>()
    (local + cloud).forEach { incoming ->
        val key = identity(incoming)
        val existing = merged[key]
        if (existing == null) merged[key] = incoming
        else {
            val progress = if (compareProgress(incoming, existing) > 0) incoming else existing
            merged[key] = progress.copy(
                id = existing.id,
                name = existing.name.ifBlank { incoming.name },
                year = if (existing.year > 0) existing.year else incoming.year,
                genre = existing.genre.ifBlank { incoming.genre },
                status = if (existing.status == TellaTitle.STATUS_COMPLETED || incoming.status == TellaTitle.STATUS_COMPLETED)
                    TellaTitle.STATUS_COMPLETED else progress.status,
                watched = maxOf(existing.watched, incoming.watched),
                rating = maxOf(existing.rating, incoming.rating),
                posterUrl = existing.posterUrl.ifBlank { incoming.posterUrl },
                summary = existing.summary.ifBlank { incoming.summary },
                catalogId = if (existing.catalogId > 0) existing.catalogId else incoming.catalogId,
                catalogSource = existing.catalogSource.ifBlank { incoming.catalogSource },
                lastWatchedAt = maxOf(existing.lastWatchedAt, incoming.lastWatchedAt),
                favorite = existing.favorite || incoming.favorite,
                watchedMinutes = maxOf(existing.watchedMinutes, incoming.watchedMinutes)
            )
        }
    }
    val usedIds = mutableSetOf<Int>()
    var nextId = (merged.values.maxOfOrNull { it.id } ?: 0) + 1
    return merged.values.map { item ->
        if (usedIds.add(item.id)) item
        else {
            while (!usedIds.add(nextId)) nextId++
            item.copy(id = nextId++)
        }
    }
}
