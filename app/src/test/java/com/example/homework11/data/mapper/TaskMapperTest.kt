package com.example.homework11.data.mapper

import com.example.homework11.data.model.TaskDto
import com.example.homework11.domain.model.Priority
import com.example.homework11.domain.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TaskMapperTest {

    @Test
    fun `toDomain maps all fields correctly when dto is valid`() {
        val dto = TaskDto(id = 10, title = "  Купить молоко  ", priority = 2, isCompleted = true)

        val result = dto.toDomain()

        assertEquals(10, result.id)
        assertEquals("Купить молоко", result.title)
        assertEquals(Priority.HIGH, result.priority)
        assertTrue(result.isCompleted)
    }

    @Test
    fun `toDomain applies default values when dto fields are null`() {
        val dto = TaskDto(id = 1, title = null, priority = null, isCompleted = null)

        val result = dto.toDomain()

        assertEquals("Без названия", result.title)
        assertEquals(Priority.NORMAL, result.priority)
        assertFalse(result.isCompleted)
    }

    @Test
    fun `toDomain maps priority codes correctly`() {
        val lowDto = TaskDto(1, "A", priority = 1, isCompleted = false)
        val unknownDto = TaskDto(2, "B", priority = 99, isCompleted = false)

        assertEquals(Priority.LOW, lowDto.toDomain().priority)
        assertEquals(Priority.NORMAL, unknownDto.toDomain().priority)
    }

    @Test
    fun `toDto maps domain model back to dto accurately`() {
        val domain = Task(id = 5, title = "Сдать отчет", priority = Priority.HIGH, isCompleted = false)

        val dto = domain.toDto()

        assertEquals(5, dto.id)
        assertEquals("Сдать отчет", dto.title)
        assertEquals(2, dto.priority)
        assertEquals(false, dto.isCompleted)
    }

    @Test
    fun `toDomainList converts list of dtos to list of domain models`() {
        val dtos = listOf(
            TaskDto(1, "Первая", 1, false),
            TaskDto(2, "Вторая", 2, true)
        )

        val result = dtos.toDomainList()

        assertEquals(2, result.size)
        assertEquals("Первая", result[0].title)
        assertEquals("Вторая", result[1].title)
    }
}
