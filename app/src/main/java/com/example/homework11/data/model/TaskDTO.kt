package com.example.homework11.data.model

data class TaskDto(
    val id: Int,
    val title: String?,
    val priority: Int?, // 1 - LOW, 2 - HIGH, остальное - NORMAL
    val isCompleted: Boolean?
)