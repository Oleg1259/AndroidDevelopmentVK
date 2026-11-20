package com.example.homework11.domain.usecase

import com.example.homework11.domain.model.Task
import com.example.homework11.domain.repository.TaskRepository

class GetActiveTasksUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(userId: String, query: String = ""): Result<List<Task>> {
        if (userId.isBlank()) {
            return Result.failure(IllegalArgumentException("User ID cannot be blank"))
        }

        val cleanQuery = query.trim()

        return repository.getTasks(userId).map { tasks ->
            tasks
                .filter { !it.isCompleted }
                .filter { cleanQuery.isEmpty() || it.title.contains(cleanQuery, ignoreCase = true) }
                .sortedByDescending { it.priority }
        }
    }
}
