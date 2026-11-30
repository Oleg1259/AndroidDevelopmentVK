package com.example.homework12

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.Room
import com.example.homework12.data.local.AppDatabase
import com.example.homework12.data.local.entity.AppDetailsEntity
import com.example.homework12.data.mapper.AppDetailsMapper
import com.example.homework12.data.repository.AppDetailsRepositoryImpl
import com.example.homework12.domain.usecase.ObserveAppDetailsUseCase
import com.example.homework12.domain.usecase.SyncAppDetailsUseCase
import com.example.homework12.domain.usecase.ToggleWishlistUseCase
import com.example.homework12.presentation.appdetails.AppDetailsScreen
import com.example.homework12.presentation.appdetails.AppDetailsViewModel
import kotlinx.coroutines.launch


class MainActivity : ComponentActivity() {

    // В реальном проекте эти зависимости выносятся в Hilt / Koin / AppContainer
    private val database by lazy {
        Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "app_store.db"
        )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    private val repository by lazy {
        AppDetailsRepositoryImpl(
            appDetailsDao = database.appDetailsDao(),
            entityMapper = AppDetailsMapper()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val testAppId = "app_1"

        // Предзаполняем БД тестовой записью при первом запуске, чтобы экран сразу открылся
        lifecycleScope.launch {
            database.appDetailsDao().insertAppDetails(
                AppDetailsEntity(
                    id = testAppId,
                    name = "VK Музыка",
                    developer = "VK",
                    description = "Миллионы треков, подкасты и рекомендации для каждого.",
                    iconUrl = "",
                    isInWishlist = false
                )
            )
        }

        setContent {
            val viewModel: AppDetailsViewModel = viewModel(
                factory = AppDetailsViewModelFactory(
                    appId = testAppId,
                    observeAppDetailsUseCase = ObserveAppDetailsUseCase(repository),
                    syncAppDetailsUseCase = SyncAppDetailsUseCase(repository),
                    toggleWishlistUseCase = ToggleWishlistUseCase(repository)
                )
            )

            AppDetailsScreen(
                viewModel = viewModel,
                onBackClick = { finish() }
            )
        }
    }
}

class AppDetailsViewModelFactory(
    private val appId: String,
    private val observeAppDetailsUseCase: ObserveAppDetailsUseCase,
    private val syncAppDetailsUseCase: SyncAppDetailsUseCase,
    private val toggleWishlistUseCase: ToggleWishlistUseCase
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppDetailsViewModel::class.java)) {
            return AppDetailsViewModel(
                appId = appId,
                observeAppDetailsUseCase = observeAppDetailsUseCase,
                syncAppDetailsUseCase = syncAppDetailsUseCase,
                toggleWishlistUseCase = toggleWishlistUseCase
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}