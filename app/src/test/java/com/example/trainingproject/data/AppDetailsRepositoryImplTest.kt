package com.example.trainingproject.data.appdetails

import com.example.trainingproject.domain.appdetails.AppDetails
import com.example.trainingproject.domain.appdetails.AppDetailsRepository
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class AppDetailsRepositoryImplTest {

    private lateinit var appDetailsApi: AppDetailsApi
    private lateinit var mapper: AppDetailsMapper
    private lateinit var repository: AppDetailsRepository

    @BeforeEach
    fun setUp() {
        appDetailsApi = mock()
        mapper = mock()
        repository = AppDetailsRepositoryImpl(appDetailsApi, mapper)
    }

    // API возвращает DTO, маппер преобразует его в Domain-модель, репозиторий возвращает результат
    @Test
    fun `getAppDetails should return mapped domain model on success`(): Unit = runTest {
        val appId = "123"
        val mockDto: AppDetailsDto = mock()
        val expectedDomain: AppDetails = mock()

        whenever(appDetailsApi.getAppDetails(appId)) doReturn mockDto
        whenever(mapper.toDomain(mockDto)) doReturn expectedDomain

        val result = repository.getAppDetails(appId)

        assertEquals(expectedDomain, result)
        verify(appDetailsApi, times(1)).getAppDetails(appId)
        verify(mapper, times(1)).toDomain(mockDto)
    }

    // Проверяет обработку ошибки сети, если API выбрасывает исключение, репозиторий пробрасывает его дальше и не вызывает маппер
    @Test
    fun `getAppDetails should propagate exception when api fails`() = runTest {
        val appId = "123"
        whenever(appDetailsApi.getAppDetails(appId)).thenAnswer {
            throw RuntimeException("Network error")
        }

        assertThrows<RuntimeException> {
            repository.getAppDetails(appId)
        }

        verifyNoInteractions(mapper)
    }

    // Проверяет обработку ошибки маппинга, если API отработал успешно, но маппер упал с ошибкой, репозиторий пробрасывает исключение наружу
    @Test
    fun `getAppDetails should propagate exception when mapper fails`(): Unit = runTest {
        val appId = "123"
        val mockDto: AppDetailsDto = mock()

        whenever(appDetailsApi.getAppDetails(appId)) doReturn mockDto
        whenever(mapper.toDomain(mockDto)).thenAnswer {
            throw IllegalStateException("Mapping error")
        }

        assertThrows<IllegalStateException> {
            repository.getAppDetails(appId)
        }

        verify(appDetailsApi, times(1)).getAppDetails(appId)
        verify(mapper, times(1)).toDomain(mockDto)
    }

    // Проверяет строгий порядок операций и отсутствие лишних взаимодействий, сначала запрос в API, затем маппинг, и больше никаких вызовов
    @Test
    fun `getAppDetails should call api before mapper and have no extra interactions`(): Unit = runTest {
        val appId = "456"
        val mockDto: AppDetailsDto = mock()
        val expectedDomain: AppDetails = mock()

        whenever(appDetailsApi.getAppDetails(appId)) doReturn mockDto
        whenever(mapper.toDomain(mockDto)) doReturn expectedDomain

        repository.getAppDetails(appId)

        val inOrder = inOrder(appDetailsApi, mapper)
        inOrder.verify(appDetailsApi).getAppDetails(appId)
        inOrder.verify(mapper).toDomain(mockDto)

        verifyNoMoreInteractions(appDetailsApi, mapper)
    }

    // Проверяет передачу граничных значений (пустая строка), репозиторий должен передать id в API без изменений
    @Test
    fun `getAppDetails should pass empty id directly to api`(): Unit = runTest {
        val emptyId = ""
        val mockDto: AppDetailsDto = mock()
        val expectedDomain: AppDetails = mock()

        whenever(appDetailsApi.getAppDetails(any())) doReturn mockDto
        whenever(mapper.toDomain(mockDto)) doReturn expectedDomain

        val result = repository.getAppDetails(emptyId)

        assertEquals(expectedDomain, result)
        verify(appDetailsApi, times(1)).getAppDetails(emptyId)
    }
}
