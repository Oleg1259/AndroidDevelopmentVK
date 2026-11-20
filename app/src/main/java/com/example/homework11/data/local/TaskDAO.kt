package com.example.homework11.data.local

import com.example.homework11.data.model.TaskDto

interface TaskDao {
    suspend fun getCachedTasks(): List<TaskDto>
    suspend fun saveTasks(tasks: List<TaskDto>)
    suspend fun insertTask(task: TaskDto)
}