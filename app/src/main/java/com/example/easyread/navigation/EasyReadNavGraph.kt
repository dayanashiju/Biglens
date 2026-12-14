package com.example.easyread.navigation

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.easyread.ui.screens.CameraScreen
import com.example.easyread.ui.screens.HomeScreen
import com.example.easyread.ui.screens.ProcessingScreen
import com.example.easyread.ui.screens.ResultScreen
import com.example.easyread.ui.screens.SettingsScreen
import com.example.easyread.viewmodel.EasyReadViewModel

@Composable
fun EasyReadNavGraph(
    viewModel: EasyReadViewModel,
    navController: NavHostController = rememberNavController()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // Zero-permission Android Photo Picker launcher shared across screens
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { selectedUri: Uri? ->
        if (selectedUri != null) {
            viewModel.processImageUri(
                uri = selectedUri,
                deleteTempAfterProcessing = false
            )
            navController.navigate(Routes.PROCESSING) {
                launchSingleTop = true
            }
        }
    }

    val launchPhotoPicker = {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            HomeScreen(
                uiState = uiState,
                onScanTextClick = {
                    viewModel.onRetakePhoto()
                    navController.navigate(Routes.CAMERA) {
                        launchSingleTop = true
                    }
                },
                onChoosePhotoClick = launchPhotoPicker,
                onOpenSettingsClick = {
                    navController.navigate(Routes.SETTINGS) {
                        launchSingleTop = true
                    }
                },
                onSelectLanguage = viewModel::setSpeechLanguage
            )
        }

        composable(Routes.CAMERA) {
            CameraScreen(
                pendingCapturedUri = uiState.pendingCapturedUri,
                cameraErrorMessage = uiState.cameraErrorMessage,
                onPhotoCaptured = viewModel::onPhotoCaptured,
                onRetakePhoto = viewModel::onRetakePhoto,
                onUsePhoto = { uri ->
                    viewModel.processImageUri(
                        uri = uri,
                        deleteTempAfterProcessing = true
                    )
                    navController.navigate(Routes.PROCESSING) {
                        popUpTo(Routes.CAMERA) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onChoosePhotoInstead = launchPhotoPicker,
                onCameraError = viewModel::onCameraError,
                onBack = {
                    viewModel.onRetakePhoto()
                    navController.popBackStack()
                }
            )
        }

        composable(Routes.PROCESSING) {
            ProcessingScreen(
                scanResult = uiState.scanResult,
                onProcessingFinished = {
                    navController.navigate(Routes.RESULT) {
                        popUpTo(Routes.PROCESSING) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onCancel = {
                    viewModel.cancelProcessing()
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.RESULT) {
            ResultScreen(
                uiState = uiState,
                onIncreaseFontSize = viewModel::increaseReadingFontSize,
                onDecreaseFontSize = viewModel::decreaseReadingFontSize,
                onReadAloud = viewModel::startReadAloud,
                onPauseSpeech = viewModel::pauseSpeech,
                onResumeSpeech = viewModel::resumeSpeech,
                onStopSpeech = viewModel::stopSpeech,
                onSelectSpeed = viewModel::setSpeechSpeed,
                onSelectLanguage = viewModel::setSpeechLanguage,
                onToggleDetails = viewModel::toggleDetailsExpanded,
                onScanAgain = {
                    viewModel.stopSpeech()
                    viewModel.onRetakePhoto()
                    navController.navigate(Routes.CAMERA) {
                        popUpTo(Routes.HOME) { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onChooseAnotherPhoto = {
                    viewModel.stopSpeech()
                    launchPhotoPicker()
                },
                onOpenSettings = {
                    viewModel.stopSpeech()
                    navController.navigate(Routes.SETTINGS) {
                        launchSingleTop = true
                    }
                },
                onBackHome = {
                    viewModel.stopSpeech()
                    navController.popBackStack(Routes.HOME, inclusive = false)
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                uiState = uiState,
                onSelectLanguage = viewModel::setSpeechLanguage,
                onSelectSpeed = viewModel::setSpeechSpeed,
                onTestVoice = viewModel::testVoice,
                onStopVoice = viewModel::stopSpeech,
                onChangeDefaultFontSize = viewModel::setDefaultFontSizeSp,
                onToggleHighContrast = viewModel::setHighContrastEnabled,
                onBack = {
                    viewModel.stopSpeech()
                    navController.popBackStack()
                }
            )
        }
    }
}
