package com.juliaemanuelep.tella.domain.repository

import com.juliaemanuelep.tella.domain.model.TellaTitle

interface TellaLibraryRepository {
    suspend fun getLibrary(): List<TellaTitle>
    suspend fun replaceLibrary(titles: List<TellaTitle>)
    suspend fun updateTitle(title: TellaTitle)
}
