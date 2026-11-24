package com.example.trainingproject.domain.appdetails

import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class GetAppDetailsUseCaseTest {

    private lateinit var appDetailsRepository: AppDetailsRepository
    private lateinit var useCase: GetAppDetailsUseCase

    @BeforeEach
    fun setUp() {
        appDetailsRepository = mock()
        useCase = GetAppDetailsUseCase(appDetailsRepository)
    }

    // UseCase запрашивает данные у репозитория и возвращает полученную Domain-модель без изменений
    @Test
    fun `invoke should return app details from repository on success`(): Unit = runTest {
        val appId = "123"
        val expectedDetails: AppDetails = mock()
        whenever(appDetailsRepository.getAppDetails(appId)) doReturn expectedDetails

        val result = useCase(appId)

        assertEquals(expectedDetails, result)
        verify(appDetailsRepository, times(1)).getAppDetails(appId)
    }

    // Проверяет обработку исключений, если репозиторий выбрасывает ошибку, UseCase не перехватывает её, а пробрасывает выше
    @Test
    fun `invoke should propagate exception when repository throws error`() = runTest {
        val appId = "123"
        whenever(appDetailsRepository.getAppDetails(appId)).thenAnswer {
            throw RuntimeException("Failed to fetch app details")
        }

        assertThrows<RuntimeException> {
            useCase(appId)
        }

        verify(appDetailsRepository, times(1)).getAppDetails(appId)
    }

    // Проверяет отсутствие лишних обращений к репозиторию, за один вызов UseCase должен происходить ровно один вызов getAppDetails
    @Test
    fun `invoke should interact with repository only once without extra calls`(): Unit = runTest {
        val appId = "456"
        val expectedDetails: AppDetails = mock()
        whenever(appDetailsRepository.getAppDetails(appId)) doReturn expectedDetails

        useCase(appId)

        verify(appDetailsRepository, times(1)).getAppDetails(appId)
        verifyNoMoreInteractions(appDetailsRepository)
    }

    // Проверяет работу с граничными значениями, пустой id должен передаваться в репозиторий напрямую без модификации
    @Test
    fun `invoke should pass empty id directly to repository`(): Unit = runTest {
        val emptyId = ""
        val expectedDetails: AppDetails = mock()
        whenever(appDetailsRepository.getAppDetails(any())) doReturn expectedDetails

        val result = useCase(emptyId)

        assertEquals(expectedDetails, result)
        verify(appDetailsRepository, times(1)).getAppDetails(emptyId)
    }

    // Проверяет независимость последовательных вызовов, при вызове UseCase с разными id каждый раз возвращаются соответствующие данные
    @Test
    fun `invoke should return corresponding details for multiple sequential calls`(): Unit = runTest {
        val firstId = "1"
        val secondId = "2"
        val firstDetails: AppDetails = mock()
        val secondDetails: AppDetails = mock()

        whenever(appDetailsRepository.getAppDetails(firstId)) doReturn firstDetails
        whenever(appDetailsRepository.getAppDetails(secondId)) doReturn secondDetails

        val firstResult = useCase(firstId)
        val secondResult = useCase(secondId)

        assertEquals(firstDetails, firstResult)
        assertEquals(secondDetails, secondResult)
        verify(appDetailsRepository, times(1)).getAppDetails(firstId)
        verify(appDetailsRepository, times(1)).getAppDetails(secondId)
    }
}
