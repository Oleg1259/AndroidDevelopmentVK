package com.example.homework11.domain.model

enum class Priority { LOW, NORMAL, HIGH }

data class Task(
    val id: Int,
    val title: String,
    val priority: Priority,
    val isCompleted: Boolean
)