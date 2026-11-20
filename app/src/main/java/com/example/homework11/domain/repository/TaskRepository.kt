package com.example.homework11.domain.repository

import com.example.homework11.domain.model.Task

interface TaskRepository {
    suspend fun getTasks(userId: String): Result<List<Task>>
    suspend fun addTask(task: Task): Result<Task>
}
