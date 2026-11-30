package com.example.homework12.presentation.appdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.homework12.domain.usecase.ObserveAppDetailsUseCase
import com.example.homework12.domain.usecase.SyncAppDetailsUseCase
import com.example.homework12.domain.usecase.ToggleWishlistUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppDetailsViewModel(
    private val appId: String,
    private val observeAppDetailsUseCase: ObserveAppDetailsUseCase,
    private val syncAppDetailsUseCase: SyncAppDetailsUseCase,
    private val toggleWishlistUseCase: ToggleWishlistUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state: StateFlow<AppDetailsState> = _state.asStateFlow()

    init {
        observeAppDetails()
        loadInitialData()
    }

    private fun observeAppDetails() {
        viewModelScope.launch {
            observeAppDetailsUseCase(appId)
                .catch { _state.value = AppDetailsState.Error }
                .collect { appDetails ->
                    _state.update { currentState ->
                        val isCollapsed = (currentState as? AppDetailsState.Content)
                            ?.descriptionCollapsed ?: true

                        AppDetailsState.Content(
                            appDetails = appDetails,
                            descriptionCollapsed = isCollapsed
                        )
                    }
                }
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            try {
                // Стейт Content обновится автоматически через Flow после записи в БД
                syncAppDetailsUseCase(appId)
            } catch (e: Exception) {
                // Показываем ошибку только если данных еще нет на экране
                if (_state.value !is AppDetailsState.Content) {
                    _state.value = AppDetailsState.Error
                }
            }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            toggleWishlistUseCase(appId)
        }
    }

    fun toggleDescription() {
        _state.update { currentState ->
            if (currentState is AppDetailsState.Content) {
                currentState.copy(descriptionCollapsed = !currentState.descriptionCollapsed)
            } else {
                currentState
            }
        }
    }
}