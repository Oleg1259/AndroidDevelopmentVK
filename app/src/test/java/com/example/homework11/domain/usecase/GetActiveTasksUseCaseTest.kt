package com.example.homework11.domain.usecase

import com.example.homework11.domain.model.Priority
import com.example.homework11.domain.model.Task
import com.example.homework11.domain.repository.TaskRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test


class GetActiveTasksUseCaseTest {

    private val repository: TaskRepository = mockk()
    private lateinit var useCase: GetActiveTasksUseCase

    @Before
    fun setUp() {
        useCase = GetActiveTasksUseCase(repository)
    }

    @Test
    fun `invoke returns failure and does not call repository when userId is blank`() = runTest {
        val result = useCase(userId = "   ")

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
        coVerify(exactly = 0) { repository.getTasks(any()) }
    }

    @Test
    fun `invoke filters out completed tasks`() = runTest {
        val tasks = listOf(
            Task(1, "Активная", Priority.NORMAL, isCompleted = false),
            Task(2, "Завершенная", Priority.HIGH, isCompleted = true)
        )
        coEvery { repository.getTasks("u1") } returns Result.success(tasks)

        val result = useCase("u1")

        val list = result.getOrThrow()
        assertEquals(1, list.size)
        assertEquals(1, list.first().id)
    }

    @Test
    fun `invoke sorts active tasks by priority descending`() = runTest {
        val tasks = listOf(
            Task(1, "Низкий", Priority.LOW, false),
            Task(2, "Высокий", Priority.HIGH, false),
            Task(3, "Обычный", Priority.NORMAL, false)
        )
        coEvery { repository.getTasks("u1") } returns Result.success(tasks)

        val result = useCase("u1")

        val list = result.getOrThrow()
        assertEquals(listOf(Priority.HIGH, Priority.NORMAL, Priority.LOW), list.map { it.priority })
    }

    @Test
    fun `invoke filters tasks by trimmed case-insensitive query`() = runTest {
        val tasks = listOf(
            Task(1, "Изучить Jetpack Compose", Priority.NORMAL, false),
            Task(2, "Купить продукты", Priority.NORMAL, false)
        )
        coEvery { repository.getTasks("u1") } returns Result.success(tasks)

        val result = useCase("u1", query = "  compose  ")

        val list = result.getOrThrow()
        assertEquals(1, list.size)
        assertEquals(1, list.first().id)
    }

    @Test
    fun `invoke propagates failure from repository`() = runTest {
        val error = IllegalStateException("DB corrupted")
        coEvery { repository.getTasks("u1") } returns Result.failure(error)

        val result = useCase("u1")

        assertTrue(result.isFailure)
        assertEquals(error, result.exceptionOrNull())
    }
}
