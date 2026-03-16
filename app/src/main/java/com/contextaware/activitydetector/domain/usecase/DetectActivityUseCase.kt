package com.contextaware.activitydetector.domain.usecase

import android.graphics.Bitmap
import com.contextaware.activitydetector.domain.entity.ActivityResult
import com.contextaware.activitydetector.domain.repository.ActivityRepository
import javax.inject.Inject

/**
 * Use case that encapsulates the business logic for detecting an activity from an image.
 *
 * Single responsibility: delegate to the repository and return the result.
 * The ViewModel calls this; it never touches the repository directly.
 */
class DetectActivityUseCase @Inject constructor(
    private val repository: ActivityRepository
) {
    suspend operator fun invoke(bitmap: Bitmap): Result<ActivityResult> =
        repository.detectActivity(bitmap)
}
