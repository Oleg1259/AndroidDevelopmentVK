package com.example.homework12.domain.model

data class AppDetails(
    val id: String,
    val name: String,
    val developer: String,
    val description: String,
    val iconUrl: String,
    val isInWishlist: Boolean = false
)