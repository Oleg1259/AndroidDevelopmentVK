package com.example.homework12.domain.repository

import com.example.homework12.domain.model.AppDetails
import kotlinx.coroutines.flow.Flow

interface AppDetailsRepository {
    fun observeAppDetails(id: String): Flow<AppDetails>
    suspend fun fetchAndSaveAppDetails(id: String)
    suspend fun toggleWishlist(id: String)
}