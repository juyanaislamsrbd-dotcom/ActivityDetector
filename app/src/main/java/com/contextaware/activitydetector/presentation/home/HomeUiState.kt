package com.contextaware.activitydetector.presentation.home

/**
 * Represents every possible UI state for the Home screen.
 *
 * The ViewModel emits one of these via a StateFlow; the Activity reacts accordingly.
 */
sealed class HomeUiState {

    /** Initial state — nothing has happened yet. */
    object Idle : HomeUiState()

    /** A request is in-flight; show a loading indicator. */
    object Loading : HomeUiState()

    /** Gemini responded successfully with the detected [activityName]. */
    data class Success(val activityName: String) : HomeUiState()

    /** Something went wrong; [message] describes the error for the user. */
    data class Error(val message: String) : HomeUiState()
}
