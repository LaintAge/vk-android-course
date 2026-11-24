package com.example.trainingproject.data.appdetails

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class AppDetailsMapperTest {

    private lateinit var mapper: AppDetailsMapper

    @BeforeEach
    fun setUp() {
        mapper = AppDetailsMapper()
    }

    // Проверяет корректный маппинг всех полей при передаче полностью заполненного DTO
    @Test
    fun `toDomain should map all fields from dto correctly`() {
        val dto = AppDetailsDto(
            id = "app_1",
            name = "Super App",
            developer = "Best Studio",
            category = "Games",
            ageRating = 12,
            size = 45.5,
            iconUrl = "https://example.com",
            screenshotUrlList = listOf("https://example.com", "https://example.com"),
            description = "Awesome application description"
        )

        val result = mapper.toDomain(dto)

        assertEquals("app_1", result.id)
        assertEquals("Super App", result.name)
        assertEquals("Best Studio", result.developer)
        assertEquals("Games", result.category)
        assertEquals(12, result.ageRating)
        assertEquals(45.5f, result.size, 0.001f)
        assertEquals("https://example.com", result.iconUrl)
        assertEquals(listOf("https://example.com", "https://example.com"), result.screenshotUrlList)
        assertEquals("Awesome application description", result.description)
    }

    // Проверяет обработку null в screenshotUrlList: маппер должен подставить emptyList()
    @Test
    fun `toDomain should map null screenshotUrlList to empty list`() {
        val dto = AppDetailsDto(
            id = "app_2",
            name = "Minimal App",
            developer = "Indie Dev",
            category = "Tools",
            ageRating = 0,
            size = 10.0,
            iconUrl = "https://example.com",
            screenshotUrlList = null,
            description = "No screenshots"
        )

        val result = mapper.toDomain(dto)

        assertTrue(result.screenshotUrlList.isEmpty())
    }

    // Проверяет конвертацию размера файла из Double в Float при большом количестве знаков после запятой
    @Test
    fun `toDomain should accurately convert double size to float`() {
        val dto = AppDetailsDto(
            id = "app_3",
            name = "Precision App",
            developer = "Dev",
            category = "Utilities",
            ageRating = 6,
            size = 123.456789,
            iconUrl = "",
            screenshotUrlList = emptyList(),
            description = ""
        )

        val result = mapper.toDomain(dto)

        assertEquals(123.45679f, result.size, 0.0001f)
    }

    // Проверяет граничные значения (нулевые числа и пустые строки во всех текстовых полях)
    @Test
    fun `toDomain should handle empty strings and zero numeric values`() {
        val dto = AppDetailsDto(
            id = "",
            name = "",
            developer = "",
            category = "",
            ageRating = 0,
            size = 0.0,
            iconUrl = "",
            screenshotUrlList = emptyList(),
            description = ""
        )

        val result = mapper.toDomain(dto)

        assertEquals("", result.id)
        assertEquals("", result.name)
        assertEquals("", result.developer)
        assertEquals("", result.category)
        assertEquals(0, result.ageRating)
        assertEquals(0.0f, result.size)
        assertEquals("", result.iconUrl)
        assertTrue(result.screenshotUrlList.isEmpty())
        assertEquals("", result.description)
    }

    // Проверяет сохранение порядка элементов и дубликатов в списке скриншотов
    @Test
    fun `toDomain should preserve exact order of screenshots`() {
        val screenshots = listOf("url_3", "url_1", "url_2", "url_1")
        val dto = AppDetailsDto(
            id = "app_5",
            name = "Gallery App",
            developer = "Studio",
            category = "Photo",
            ageRating = 16,
            size = 80.2,
            iconUrl = "https://example.com",
            screenshotUrlList = screenshots,
            description = "Desc"
        )

        val result = mapper.toDomain(dto)

        assertEquals(screenshots, result.screenshotUrlList)
    }
}
