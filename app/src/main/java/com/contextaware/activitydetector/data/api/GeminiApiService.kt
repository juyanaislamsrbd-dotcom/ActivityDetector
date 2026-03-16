package com.contextaware.activitydetector.data.api

import android.graphics.Bitmap
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import javax.inject.Inject

/**
 * Wraps the Google Generative AI SDK to send a multimodal prompt
 * (text + image) to Gemini and return the raw text response.
 */
class GeminiApiService @Inject constructor(
    private val generativeModel: GenerativeModel
) {
    companion object {
        private const val PROMPT =
            "Look at this image carefully. What activity is the person doing? " +
            "Reply with ONLY the activity name, nothing else. " +
            "Example responses: 'Running', 'Cooking', 'Reading', 'Playing guitar'."
    }

    /**
     * Sends [bitmap] together with the activity-detection prompt to Gemini.
     * @return The raw text response from the model.
     * @throws Exception if the API call fails or the response is empty.
     */
    suspend fun detectActivityFromImage(bitmap: Bitmap): String {
        val inputContent = content {
            image(bitmap)
            text(PROMPT)
        }

        val response = generativeModel.generateContent(inputContent)
        return response.text?.trim()
            ?: throw IllegalStateException("Gemini returned an empty response.")
    }
}
