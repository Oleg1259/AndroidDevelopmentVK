package com.example.homework11.data.remote

import com.example.homework11.data.model.TaskDto

interface TaskApi {
    suspend fun getTasks(userId: String): List<TaskDto>
    suspend fun createTask(dto: TaskDto): TaskDto
}