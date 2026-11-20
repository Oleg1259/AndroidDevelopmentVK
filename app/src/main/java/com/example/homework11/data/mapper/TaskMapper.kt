package com.example.homework11.data.mapper

import com.example.homework11.data.model.TaskDto
import com.example.homework11.domain.model.Priority
import com.example.homework11.domain.model.Task

fun TaskDto.toDomain(): Task {
    return Task(
        id = id,
        title = title?.trim().orEmpty().ifEmpty { "Без названия" },
        priority = when (priority) {
            1 -> Priority.LOW
            2 -> Priority.HIGH
            else -> Priority.NORMAL
        },
        isCompleted = isCompleted ?: false
    )
}

fun Task.toDto(): TaskDto {
    return TaskDto(
        id = id,
        title = title,
        priority = when (priority) {
            Priority.LOW -> 1
            Priority.NORMAL -> 0
            Priority.HIGH -> 2
        },
        isCompleted = isCompleted
    )
}

fun List<TaskDto>.toDomainList(): List<Task> = map { it.toDomain() }