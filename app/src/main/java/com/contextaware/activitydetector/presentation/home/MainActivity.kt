package com.contextaware.activitydetector.presentation.home

import android.os.Bundle
import android.view.View
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.contextaware.activitydetector.databinding.ActivityMainBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

/**
 * The single Activity for this app.
 *
 * Responsibilities (View layer only):
 *  - Launch the system photo picker.
 *  - Forward the selected URI to the ViewModel.
 *  - Observe [HomeUiState] and update the UI accordingly.
 *
 * All business logic lives in [HomeViewModel]; this class stays as thin as possible.
 */
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: HomeViewModel by viewModels()

    // Modern photo picker (no runtime permission needed on Android 13+)
    private val photoPickerLauncher = registerForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) {
            // Show a preview of the selected image immediately
            binding.ivSelectedImage.load(uri) {
                crossfade(true)
            }
            // Trigger detection
            viewModel.detectActivityFromUri(uri)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupClickListeners()
        observeUiState()
    }

    private fun setupClickListeners() {
        binding.btnSelectPhoto.setOnClickListener {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(PickVisualMedia.ImageOnly)
            )
        }
    }

    private fun observeUiState() {
        lifecycleScope.launch {
            // repeatOnLifecycle ensures collection stops when the Activity is not visible
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    private fun renderState(state: HomeUiState) {
        // Reset all dynamic views to gone before showing the relevant one
        binding.progressBar.visibility = View.GONE
        binding.tvActivityName.visibility = View.GONE
        binding.tvResultLabel.visibility = View.GONE
        binding.tvError.visibility = View.GONE

        when (state) {
            is HomeUiState.Idle -> {
                // Nothing extra to show — default layout already visible
            }

            is HomeUiState.Loading -> {
                binding.progressBar.visibility = View.VISIBLE
                binding.btnSelectPhoto.isEnabled = false
            }

            is HomeUiState.Success -> {
                binding.btnSelectPhoto.isEnabled = true
                binding.tvResultLabel.visibility = View.VISIBLE
                binding.tvActivityName.visibility = View.VISIBLE
                binding.tvActivityName.text = state.activityName
            }

            is HomeUiState.Error -> {
                binding.btnSelectPhoto.isEnabled = true
                binding.tvError.visibility = View.VISIBLE
                binding.tvError.text = state.message
            }
        }
    }
}
