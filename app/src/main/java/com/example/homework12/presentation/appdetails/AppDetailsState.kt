package com.example.homework12.presentation.appdetails

import com.example.homework12.domain.model.AppDetails

sealed interface AppDetailsState {
    data object Loading : AppDetailsState
    data object Error : AppDetailsState
    data class Content(
        val appDetails: AppDetails,
        val descriptionCollapsed: Boolean = true
    ) : AppDetailsState {
        // Удобное свойство для прямого доступа из UI, как указано в ТЗ
        val isInWishlist: Boolean
            get() = appDetails.isInWishlist
    }
}