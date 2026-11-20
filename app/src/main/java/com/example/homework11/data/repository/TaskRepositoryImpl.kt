package com.example.homework11.data.repository

import com.example.homework11.data.local.TaskDao
import com.example.homework11.data.mapper.toDomain
import com.example.homework11.data.mapper.toDomainList
import com.example.homework11.data.mapper.toDto
import com.example.homework11.data.remote.TaskApi
import com.example.homework11.domain.model.Task
import com.example.homework11.domain.repository.TaskRepository

class TaskRepositoryImpl(
    private val api: TaskApi,
    private val dao: TaskDao
) : TaskRepository {

    override suspend fun getTasks(userId: String): Result<List<Task>> {
        return try {
            val remoteTasks = api.getTasks(userId)
            dao.saveTasks(remoteTasks)
            Result.success(remoteTasks.toDomainList())
        } catch (e: Exception) {
            val cached = dao.getCachedTasks()
            if (cached.isNotEmpty()) {
                Result.success(cached.toDomainList())
            } else {
                Result.failure(e)
            }
        }
    }

    override suspend fun addTask(task: Task): Result<Task> {
        return try {
            val createdDto = api.createTask(task.toDto())
            dao.insertTask(createdDto)
            Result.success(createdDto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
