package com.example.homework12.domain.usecase

import com.example.homework12.domain.repository.AppDetailsRepository

class SyncAppDetailsUseCase(
    private val repository: AppDetailsRepository
) {
    suspend operator fun invoke(id: String) {
        repository.fetchAndSaveAppDetails(id)
    }
}