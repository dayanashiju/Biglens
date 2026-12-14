package com.example.easyread.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.NoPhotography
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.example.R
import com.example.easyread.camera.CameraCaptureManager
import com.example.easyread.ui.components.AccessibleCard
import com.example.easyread.ui.components.LargeOutlinedActionButton
import com.example.easyread.ui.components.LargePrimaryActionButton
import com.example.easyread.ui.components.NoticeSeverity
import com.example.easyread.ui.components.SafetyNoticeBanner
import com.example.easyread.utils.TextActions

@Composable
fun CameraScreen(
    pendingCapturedUri: Uri?,
    cameraErrorMessage: String?,
    onPhotoCaptured: (Uri) -> Unit,
    onRetakePhoto: () -> Unit,
    onUsePhoto: (Uri) -> Unit,
    onChoosePhotoInstead: () -> Unit,
    onCameraError: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var hasRequestedPermission by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        hasRequestedPermission = true
    }

    // Re-check permission if the user returns from Android App Settings
    LaunchedEffect(Unit) {
        hasCameraPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    when {
        pendingCapturedUri != null -> {
            CapturedPhotoReviewContent(
                photoUri = pendingCapturedUri,
                onUsePhoto = { onUsePhoto(pendingCapturedUri) },
                onRetake = onRetakePhoto,
                onBack = {
                    onRetakePhoto()
                    onBack()
                }
            )
        }
        !hasCameraPermission -> {
            CameraPermissionContent(
                alreadyDeniedOnce = hasRequestedPermission,
                onRequestPermission = {
                    permissionLauncher.launch(Manifest.permission.CAMERA)
                },
                onOpenAppSettings = { TextActions.openAppSettings(context) },
                onChoosePhotoInstead = onChoosePhotoInstead,
                onBack = onBack
            )
        }
        else -> {
            LiveCameraCaptureContent(
                cameraErrorMessage = cameraErrorMessage,
                onPhotoCaptured = onPhotoCaptured,
                onChoosePhotoInstead = onChoosePhotoInstead,
                onCameraError = onCameraError,
                onBack = onBack
            )
        }
    }
}

@Composable
private fun CameraPermissionContent(
    alreadyDeniedOnce: Boolean,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onChoosePhotoInstead: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("camera_perm_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_back),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                AccessibleCard {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = stringResource(R.string.camera_permission_title),
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.camera_permission_rationale),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (alreadyDeniedOnce) {
                            Text(
                                text = stringResource(R.string.camera_permission_settings_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                LargePrimaryActionButton(
                    title = stringResource(R.string.camera_permission_grant),
                    icon = Icons.Filled.CameraAlt,
                    onClick = onRequestPermission,
                    testTag = "camera_allow_button"
                )

                if (alreadyDeniedOnce) {
                    LargeOutlinedActionButton(
                        title = stringResource(R.string.action_open_settings),
                        icon = Icons.Filled.Settings,
                        onClick = onOpenAppSettings,
                        testTag = "camera_open_settings_button"
                    )
                }

                LargeOutlinedActionButton(
                    title = stringResource(R.string.camera_choose_photo_instead),
                    icon = Icons.Filled.PhotoLibrary,
                    onClick = onChoosePhotoInstead,
                    testTag = "camera_perm_choose_photo_button"
                )
            }
        }
    }
}

@Composable
private fun LiveCameraCaptureContent(
    cameraErrorMessage: String?,
    onPhotoCaptured: (Uri) -> Unit,
    onChoosePhotoInstead: () -> Unit,
    onCameraError: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var cameraUnavailable by remember { mutableStateOf(false) }
    var isCapturing by remember { mutableStateOf(false) }
    var torchEnabled by remember { mutableStateOf(false) }
    var hasFlash by remember { mutableStateOf(false) }
    var boundCamera by remember { mutableStateOf<Camera?>(null) }

    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
            .build()
    }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        var provider: ProcessCameraProvider? = null

        cameraProviderFuture.addListener(
            {
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    provider = cameraProvider
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                    val selector = when {
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                            CameraSelector.DEFAULT_BACK_CAMERA
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> null
                    }

                    if (selector == null) {
                        cameraUnavailable = true
                        return@addListener
                    }

                    cameraProvider.unbindAll()
                    val camera = cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        preview,
                        imageCapture
                    )
                    boundCamera = camera
                    hasFlash = camera.cameraInfo.hasFlashUnit()
                    cameraUnavailable = false
                } catch (e: Exception) {
                    cameraUnavailable = true
                }
            },
            ContextCompat.getMainExecutor(context)
        )

        onDispose {
            runCatching { boundCamera?.cameraControl?.enableTorch(false) }
            runCatching { provider?.unbindAll() }
            boundCamera = null
        }
    }

    if (cameraUnavailable) {
        CameraUnavailableContent(
            onChoosePhotoInstead = onChoosePhotoInstead,
            onBack = onBack
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )

        // Subtle label positioning guide frame
        LabelPositionGuideOverlay(modifier = Modifier.fillMaxSize())

        // Top Bar Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.58f))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color.Black
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("camera_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.action_back),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            if (hasFlash) {
                Button(
                    onClick = {
                        val next = !torchEnabled
                        torchEnabled = next
                        runCatching { boundCamera?.cameraControl?.enableTorch(next) }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (torchEnabled) Color(0xFFFDE047) else Color.White,
                        contentColor = Color.Black
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("camera_flash_button")
                ) {
                    Icon(
                        imageVector = if (torchEnabled) Icons.Filled.FlashOn else Icons.Filled.FlashOff,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (torchEnabled) {
                            stringResource(R.string.camera_flash_on)
                        } else {
                            stringResource(R.string.camera_flash_off)
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Bottom Guidance + Large Capture Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.72f))
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!cameraErrorMessage.isNullOrBlank()) {
                SafetyNoticeBanner(
                    title = stringResource(R.string.result_error_title),
                    body = cameraErrorMessage,
                    severity = NoticeSeverity.WARNING
                )
            } else {
                Text(
                    text = stringResource(R.string.camera_guide_hint),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            Button(
                onClick = {
                    if (isCapturing) return@Button
                    isCapturing = true
                    CameraCaptureManager.capturePhoto(
                        context = context,
                        imageCapture = imageCapture,
                        onCaptured = { uri ->
                            isCapturing = false
                            onPhotoCaptured(uri)
                        },
                        onError = { message ->
                            isCapturing = false
                            onCameraError(message)
                        }
                    )
                },
                enabled = !isCapturing,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .heightIn(min = 68.dp)
                    .testTag("camera_capture_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.camera_capture),
                    style = MaterialTheme.typography.titleLarge
                )
            }

            OutlinedButton(
                onClick = onChoosePhotoInstead,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.5.dp, Color.White),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .heightIn(min = 52.dp)
                    .testTag("camera_choose_photo_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.home_choose_photo),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun LabelPositionGuideOverlay(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val boxWidth = size.width * 0.84f
        val boxHeight = size.height * 0.38f
        val left = (size.width - boxWidth) / 2f
        val top = (size.height - boxHeight) / 2.25f
        val right = left + boxWidth
        val bottom = top + boxHeight
        val cornerLen = 42.dp.toPx()
        val strokeWidth = 5.dp.toPx()
        val guideColor = Color.White.copy(alpha = 0.92f)

        // Top-left corner
        drawLine(guideColor, Offset(left, top), Offset(left + cornerLen, top), strokeWidth, StrokeCap.Round)
        drawLine(guideColor, Offset(left, top), Offset(left, top + cornerLen), strokeWidth, StrokeCap.Round)
        // Top-right corner
        drawLine(guideColor, Offset(right - cornerLen, top), Offset(right, top), strokeWidth, StrokeCap.Round)
        drawLine(guideColor, Offset(right, top), Offset(right, top + cornerLen), strokeWidth, StrokeCap.Round)
        // Bottom-left corner
        drawLine(guideColor, Offset(left, bottom), Offset(left + cornerLen, bottom), strokeWidth, StrokeCap.Round)
        drawLine(guideColor, Offset(left, bottom - cornerLen), Offset(left, bottom), strokeWidth, StrokeCap.Round)
        // Bottom-right corner
        drawLine(guideColor, Offset(right - cornerLen, bottom), Offset(right, bottom), strokeWidth, StrokeCap.Round)
        drawLine(guideColor, Offset(right, bottom - cornerLen), Offset(right, bottom), strokeWidth, StrokeCap.Round)
    }
}

@Composable
private fun CapturedPhotoReviewContent(
    photoUri: Uri,
    onUsePhoto: () -> Unit,
    onRetake: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 600.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("review_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_back),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Text(
                        text = stringResource(R.string.camera_review_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                Text(
                    text = stringResource(R.string.camera_review_hint),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Black,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
                ) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = stringResource(R.string.camera_review_title),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(20.dp))
                    )
                }

                LargePrimaryActionButton(
                    title = stringResource(R.string.camera_use_photo),
                    icon = Icons.Filled.Check,
                    onClick = onUsePhoto,
                    testTag = "review_use_photo_button"
                )

                LargeOutlinedActionButton(
                    title = stringResource(R.string.camera_retake),
                    icon = Icons.Filled.Refresh,
                    onClick = onRetake,
                    testTag = "review_retake_button"
                )
            }
        }
    }
}

@Composable
private fun CameraUnavailableContent(
    onChoosePhotoInstead: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("camera_unavailable_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_back),
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                AccessibleCard {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NoPhotography,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(56.dp)
                        )
                        Text(
                            text = stringResource(R.string.camera_unavailable_title),
                            style = MaterialTheme.typography.headlineMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(R.string.camera_unavailable_body),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                LargePrimaryActionButton(
                    title = stringResource(R.string.camera_choose_photo_instead),
                    icon = Icons.Filled.PhotoLibrary,
                    onClick = onChoosePhotoInstead,
                    testTag = "camera_unavailable_choose_photo"
                )
            }
        }
    }
}
