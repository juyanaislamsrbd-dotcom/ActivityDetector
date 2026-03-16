package com.contextaware.activitydetector.domain.repository

import android.graphics.Bitmap
import com.contextaware.activitydetector.domain.entity.ActivityResult

/**
 * Domain-layer contract for activity detection.
 * The data layer provides the concrete implementation.
 */
interface ActivityRepository {
    /**
     * Sends [bitmap] to the Gemini API and returns the detected activity.
     */
    suspend fun detectActivity(bitmap: Bitmap): Result<ActivityResult>
}
