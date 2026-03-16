package com.contextaware.activitydetector.presentation.home

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.contextaware.activitydetector.domain.usecase.DetectActivityUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * ViewModel for the Home screen.
 *
 * Owns the UI state and drives the activity-detection flow:
 *   URI selected → bitmap decoded → [DetectActivityUseCase] → UI state update.
 *
 * Uses [ApplicationContext] to resolve content URIs; this is safe because
 * ApplicationContext does not leak the Activity.
 */
@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val detectActivityUseCase: DetectActivityUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Idle)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    /**
     * Entry point called by the Activity once the user picks an image.
     * Decodes the URI to a [Bitmap] on the IO dispatcher, then calls the use case.
     */
    fun detectActivityFromUri(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading

            val bitmapResult = runCatching {
                withContext(Dispatchers.IO) {
                    decodeBitmapFromUri(uri)
                }
            }

            bitmapResult.fold(
                onSuccess = { bitmap -> runDetection(bitmap) },
                onFailure = { e ->
                    _uiState.value = HomeUiState.Error(
                        "Failed to load image: ${e.localizedMessage}"
                    )
                }
            )
        }
    }

    private suspend fun runDetection(bitmap: Bitmap) {
        detectActivityUseCase(bitmap).fold(
            onSuccess = { result ->
                _uiState.value = HomeUiState.Success(result.activityName)
            },
            onFailure = { e ->
                _uiState.value = HomeUiState.Error(
                    "Detection failed: ${e.localizedMessage}"
                )
            }
        )
    }

    /**
     * Decodes and downsamples the image at [uri] to avoid OOM errors with large gallery photos.
     * The result is capped at 1024 × 1024 px — sufficient quality for Gemini.
     */
    private fun decodeBitmapFromUri(uri: Uri): Bitmap {
        val maxSize = 1024

        // First pass: read dimensions only
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        }

        // Calculate the sample size
        options.inSampleSize = calculateInSampleSize(options, maxSize, maxSize)
        options.inJustDecodeBounds = false

        return context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: throw IllegalStateException("Could not open input stream for URI: $uri")
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val (height, width) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    /** Resets the screen back to the idle state (e.g., user taps "Try again"). */
    fun resetState() {
        _uiState.value = HomeUiState.Idle
    }
}
