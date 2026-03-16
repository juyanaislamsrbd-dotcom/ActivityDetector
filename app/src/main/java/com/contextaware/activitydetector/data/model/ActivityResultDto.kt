package com.contextaware.activitydetector.data.model

/**
 * Data Transfer Object — raw data returned from the API layer.
 * Kept separate from the domain entity so the two layers evolve independently.
 */
data class ActivityResultDto(
    val rawText: String
)
