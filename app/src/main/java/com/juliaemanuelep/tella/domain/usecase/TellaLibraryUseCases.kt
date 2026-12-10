package com.juliaemanuelep.tella.domain.usecase

import com.juliaemanuelep.tella.domain.library.calculateLibraryStats
import com.juliaemanuelep.tella.domain.library.isTitleAlreadyInLibrary
import com.juliaemanuelep.tella.domain.model.TellaLibraryStats
import com.juliaemanuelep.tella.domain.model.TellaTitle
import com.juliaemanuelep.tella.domain.repository.TellaLibraryRepository

class GetLibrary(private val repository: TellaLibraryRepository) {
    suspend operator fun invoke(): List<TellaTitle> = repository.getLibrary()
}

class GetLibraryStats {
    operator fun invoke(titles: List<TellaTitle>): TellaLibraryStats = calculateLibraryStats(titles)
}

class IsDuplicateTitle {
    operator fun invoke(titles: List<TellaTitle>, candidate: TellaTitle): Boolean =
        isTitleAlreadyInLibrary(titles, candidate)
}

class UpdateLibraryTitle(private val repository: TellaLibraryRepository) {
    suspend operator fun invoke(title: TellaTitle) = repository.updateTitle(title)
}
