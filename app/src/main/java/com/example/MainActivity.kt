package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.easyread.navigation.EasyReadNavGraph
import com.example.easyread.viewmodel.EasyReadViewModel
import com.example.ui.theme.EasyReadTheme

class MainActivity : ComponentActivity() {

    private val viewModel: EasyReadViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            EasyReadTheme(highContrast = uiState.preferences.highContrastEnabled) {
                EasyReadNavGraph(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Re-check installed TTS voices whenever returning from Android Voice Settings
        viewModel.refreshVoices()
    }

    override fun onStop() {
        super.onStop()
        viewModel.stopSpeech()
    }
}
