package com.example.homework12.presentation.appdetails

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDetailsScreen(
    viewModel: AppDetailsViewModel,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val isInWishlist = (state as? AppDetailsState.Content)?.isInWishlist ?: false

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val title = (state as? AppDetailsState.Content)?.appDetails?.name.orEmpty()
                    Text(text = title)
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Назад"
                        )
                    }
                },
                actions = {
                    // Показываем кнопку вишлиста, когда контент загружен
                    if (state is AppDetailsState.Content) {
                        IconButton(onClick = { viewModel.toggleWishlist() }) {
                            Icon(
                                imageVector = if (isInWishlist) {
                                    Icons.Filled.Favorite
                                } else {
                                    Icons.Outlined.FavoriteBorder
                                },
                                contentDescription = if (isInWishlist) {
                                    "Удалить из вишлиста"
                                } else {
                                    "Добавить в вишлист"
                                },
                                tint = if (isInWishlist) {
                                    Color.Red
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val currentState = state) {
                is AppDetailsState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is AppDetailsState.Error -> {
                    Text(
                        text = "Ошибка загрузки данных",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is AppDetailsState.Content -> {
                    AppDetailsContent(
                        state = currentState,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AppDetailsContent(
    state: AppDetailsState.Content,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = state.appDetails.name,
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = state.appDetails.developer,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = state.appDetails.description,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}