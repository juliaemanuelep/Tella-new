package com.juliaemanuelep.tella.domain

import com.juliaemanuelep.tella.domain.library.*
import com.juliaemanuelep.tella.domain.model.TellaEpisode
import com.juliaemanuelep.tella.domain.model.TellaTitle
import org.junit.Assert.*
import org.junit.Test

class TellaLibraryRulesTest {
    @Test fun duplicateIdsAreRepairedWithoutDroppingEntries() {
        val input = listOf(
            TellaTitle(4, "Dark", 2017, "Drama", "series", "watching"),
            TellaTitle(4, "Duna", 2021, "Ficção", "movie", "planned"),
            TellaTitle(0, "Ruptura", 2022, "Drama", "series", "planned")
        )
        val result = ensureUniqueTitleIds(input)
        assertEquals(3, result.size)
        assertEquals(3, result.map { it.id }.distinct().size)
        assertTrue(result.all { it.id > 0 })
    }

    @Test fun episodeAdvanceUsesCatalogSeasonBoundaries() {
        val title = TellaTitle(1, "Dark", 2017, "Drama", "series", "watching", season = 1, episode = 8, pending = 4, watched = 7, catalogId = 99, catalogSource = "tvmaze")
        val updated = advanceSeriesEpisode(title, mapOf(1 to 8, 2 to 10))
        assertEquals(2, updated.season)
        assertEquals(1, updated.episode)
        assertEquals(8, updated.watched)
        assertEquals(3, updated.pending)
    }

    @Test fun catalogLinkedSeriesDoesNotAdvanceWithoutRealEpisodeCounts() {
        val title = TellaTitle(1, "Dark", 2017, "Drama", "series", "watching", catalogId = 99, catalogSource = "tvmaze")
        assertEquals(title, advanceSeriesEpisode(title))
    }

    @Test fun finalEpisodeCompletesSeriesWithoutGoingPastLastEpisode() {
        val title = TellaTitle(1, "Dark", 2017, "Drama", "series", "watching", season = 2, episode = 10, watched = 19, catalogId = 99, catalogSource = "tvmaze")
        val updated = advanceSeriesEpisode(title, mapOf(1 to 8, 2 to 10))
        assertEquals("completed", updated.status)
        assertEquals(10, updated.episode)
        assertEquals(20, updated.watched)
    }

    @Test fun mergeKeepsExclusiveEntriesAndFavoriteState() {
        val local = listOf(TellaTitle(1, "Dark", 2017, "Drama", "series", "watching", watched = 5, favorite = true, catalogId = 10, catalogSource = "tvmaze"))
        val cloud = listOf(
            TellaTitle(8, "Dark", 2017, "Drama", "series", "watching", watched = 8, catalogId = 10, catalogSource = "tvmaze"),
            TellaTitle(2, "Duna", 2021, "Ficção", "movie", "planned")
        )
        val merged = mergeTitleLibraries(local, cloud)
        assertEquals(2, merged.size)
        assertEquals(8, merged.first().watched)
        assertTrue(merged.first().favorite)
        assertEquals("Duna", merged.last().name)
    }

    @Test fun statisticsHandleEmptyLibraryAndCompletedItems() {
        assertEquals(0, calculateLibraryStats(emptyList()).completionPercent)
        val titles = listOf(
            TellaTitle(1, "Dark", 2017, "Drama", "series", "completed", watched = 20, watchedMinutes = 900),
            TellaTitle(2, "Duna", 2021, "Ficção", "movie", "completed")
        )
        val stats = calculateLibraryStats(titles)
        assertEquals(30, stats.estimatedHours / 1) // 900 minutes / 60
        assertEquals(100, stats.completionPercent)
    }

    @Test fun runtimeUsesOnlyKnownEpisodeDurations() {
        val episodes = listOf(
            TellaEpisode(1, 1, "Pilot", runtime = 50),
            TellaEpisode(1, 2, "Second", runtime = 0),
            TellaEpisode(1, 3, "Third", runtime = 60)
        )
        assertEquals(50, calculateWatchedRuntimeMinutes(2, episodes))
    }

    @Test fun duplicateDetectionSeparatesTypeAndCatalogSource() {
        val existing = listOf(TellaTitle(1, "Dark", 2017, "Drama", "series", "watching", catalogId = 5, catalogSource = "tvmaze"))
        assertTrue(isTitleAlreadyInLibrary(existing, TellaTitle(2, "Dark", 2017, "", "series", "planned", catalogId = 5, catalogSource = "TVMAZE")))
        assertFalse(isTitleAlreadyInLibrary(existing, TellaTitle(3, "Dark", 2017, "", "series", "planned", catalogId = 5, catalogSource = "tmdb")))
    }
}
