package com.example.homework12.domain.usecase

import com.example.homework12.domain.model.AppDetails
import com.example.homework12.domain.repository.AppDetailsRepository
import kotlinx.coroutines.flow.Flow

class ObserveAppDetailsUseCase(
    private val repository: AppDetailsRepository
) {
    operator fun invoke(id: String): Flow<AppDetails> {
        return repository.observeAppDetails(id)
    }
}