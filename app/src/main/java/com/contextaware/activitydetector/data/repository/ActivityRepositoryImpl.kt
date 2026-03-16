package com.contextaware.activitydetector.data.repository

import android.graphics.Bitmap
import com.contextaware.activitydetector.data.api.GeminiApiService
import com.contextaware.activitydetector.domain.entity.ActivityResult
import com.contextaware.activitydetector.domain.repository.ActivityRepository
import javax.inject.Inject

/**
 * Concrete implementation of [ActivityRepository].
 *
 * Responsibilities:
 *  - Call [GeminiApiService] with the bitmap.
 *  - Map the raw API response to the domain [ActivityResult] entity.
 *  - Wrap any exception in a [Result.failure] so the ViewModel never crashes.
 */
class ActivityRepositoryImpl @Inject constructor(
    private val geminiApiService: GeminiApiService
) : ActivityRepository {

    override suspend fun detectActivity(bitmap: Bitmap): Result<ActivityResult> =
        runCatching {
            val rawText = geminiApiService.detectActivityFromImage(bitmap)

            // Sanitize: take only the first line in case the model adds extra text
            val activityName = rawText.lines().firstOrNull()?.trim()
                ?: throw IllegalStateException("Could not parse activity from response.")

            ActivityResult(activityName = activityName)
        }
}
