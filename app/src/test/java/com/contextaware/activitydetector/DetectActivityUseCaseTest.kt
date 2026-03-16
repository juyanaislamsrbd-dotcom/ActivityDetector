package com.contextaware.activitydetector

import android.graphics.Bitmap
import com.contextaware.activitydetector.domain.entity.ActivityResult
import com.contextaware.activitydetector.domain.repository.ActivityRepository
import com.contextaware.activitydetector.domain.usecase.DetectActivityUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class DetectActivityUseCaseTest {

    private val repository: ActivityRepository = mock()
    private val useCase = DetectActivityUseCase(repository)
    private val fakeBitmap: Bitmap = mock()

    @Test
    fun `returns success when repository succeeds`() = runTest {
        val expected = ActivityResult("Running")
        whenever(repository.detectActivity(any())).thenReturn(Result.success(expected))

        val result = useCase(fakeBitmap)

        assertTrue(result.isSuccess)
        assertEquals("Running", result.getOrNull()?.activityName)
    }

    @Test
    fun `returns failure when repository throws`() = runTest {
        val exception = RuntimeException("Network error")
        whenever(repository.detectActivity(any())).thenReturn(Result.failure(exception))

        val result = useCase(fakeBitmap)

        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }
}
