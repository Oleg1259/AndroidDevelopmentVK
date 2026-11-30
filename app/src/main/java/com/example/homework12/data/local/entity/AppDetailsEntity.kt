package com.example.homework12.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_details")
data class AppDetailsEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val developer: String,
    val description: String,
    val iconUrl: String,
    val isInWishlist: Boolean = false
)