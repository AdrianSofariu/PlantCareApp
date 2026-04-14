package com.example.nativeplantapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.nativeplantapp.domain.usecase.ObserveSyncErrorsUseCase

import com.example.nativeplantapp.navigation.NavGraph
import com.example.nativeplantapp.ui.theme.NativePlantAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var observeSyncErrors: ObserveSyncErrorsUseCase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val globalSnackbarHostState = SnackbarHostState()

        enableEdgeToEdge()

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                observeSyncErrors().collect { errorMessage ->
                    globalSnackbarHostState.showSnackbar(
                        message = errorMessage,
                        actionLabel = "DISMISS",
                        duration = SnackbarDuration.Long
                    )
                }
            }
        }

        setContent {
            NativePlantAppTheme {
                Surface{
                    NavGraph(globalSnackbarHostState = globalSnackbarHostState)
                }
            }
        }
    }
}