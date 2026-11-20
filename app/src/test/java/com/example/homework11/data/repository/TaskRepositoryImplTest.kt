package com.example.homework11.data.repository

import com.example.homework11.data.local.TaskDao
import com.example.homework11.data.model.TaskDto
import com.example.homework11.data.remote.TaskApi
import com.example.homework11.domain.model.Priority
import com.example.homework11.domain.model.Task
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class TaskRepositoryImplTest {

    private val api: TaskApi = mockk()
    private val dao: TaskDao = mockk(relaxed = true)
    private lateinit var repository: TaskRepositoryImpl

    @Before
    fun setUp() {
        repository = TaskRepositoryImpl(api, dao)
    }

    @Test
    fun `getTasks fetches from api caches to dao and returns domain list`() = runTest {
        val remoteDtos = listOf(TaskDto(1, "API Task", 2, false))
        coEvery { api.getTasks("user_1") } returns remoteDtos

        val result = repository.getTasks("user_1")

        assertTrue(result.isSuccess)
        assertEquals("API Task", result.getOrNull()?.first()?.title)
        coVerify(exactly = 1) { dao.saveTasks(remoteDtos) }
    }

    @Test
    fun `getTasks returns cached data when api throws exception and cache is not empty`() = runTest {
        val cachedDtos = listOf(TaskDto(2, "Cached Task", 1, false))
        coEvery { api.getTasks("user_1") } throws IOException("Network error")
        coEvery { dao.getCachedTasks() } returns cachedDtos

        val result = repository.getTasks("user_1")

        assertTrue(result.isSuccess)
        assertEquals("Cached Task", result.getOrNull()?.first()?.title)
    }

    @Test
    fun `getTasks returns failure when api throws exception and cache is empty`() = runTest {
        coEvery { api.getTasks("user_1") } throws IOException("Network error")
        coEvery { dao.getCachedTasks() } returns emptyList()

        val result = repository.getTasks("user_1")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
    }

    @Test
    fun `addTask sends dto to api saves response to dao and returns domain model`() = runTest {
        val newTask = Task(0, "Новая задача", Priority.NORMAL, false)
        val createdDto = TaskDto(100, "Новая задача", 0, false)
        coEvery { api.createTask(any()) } returns createdDto

        val result = repository.addTask(newTask)

        assertTrue(result.isSuccess)
        assertEquals(100, result.getOrNull()?.id)
        coVerify(exactly = 1) { dao.insertTask(createdDto) }
    }

    @Test
    fun `addTask returns failure and skips dao when api fails`() = runTest {
        val newTask = Task(0, "Новая задача", Priority.NORMAL, false)
        coEvery { api.createTask(any()) } throws RuntimeException("Server 500")

        val result = repository.addTask(newTask)

        assertTrue(result.isFailure)
        coVerify(exactly = 0) { dao.insertTask(any()) }
    }
}
