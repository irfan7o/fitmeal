package com.fitmeal.app.ui.scan

import android.Manifest
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.view.PreviewView
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import com.fitmeal.app.R
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    onNavigateToResult: (barcodeValue: String?, barcodeFormat: String?, ocrText: String?) -> Unit,
    viewModel: ScanViewModel = viewModel()
) {
    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)
    val scanMode by viewModel.scanMode.collectAsState()
    val uiState by viewModel.uiState.collectAsState()
    
    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is ScanUiState.BarcodeDetected -> {
                onNavigateToResult(state.value, state.format, null)
                viewModel.resetState()
            }
            is ScanUiState.OcrCompleted -> {
                onNavigateToResult(null, null, state.text)
                viewModel.resetState()
            }
            else -> {}
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.scan_title)) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Scan mode selector
            TabRow(selectedTabIndex = if (scanMode == ScanMode.BARCODE) 0 else 1) {
                Tab(
                    selected = scanMode == ScanMode.BARCODE,
                    onClick = { viewModel.setScanMode(ScanMode.BARCODE) },
                    text = { Text(stringResource(R.string.scan_mode_barcode)) }
                )
                Tab(
                    selected = scanMode == ScanMode.LABEL,
                    onClick = { viewModel.setScanMode(ScanMode.LABEL) },
                    text = { Text(stringResource(R.string.scan_mode_label)) }
                )
            }
            
            if (cameraPermissionState.status.isGranted) {
                CameraContent(
                    scanMode = scanMode,
                    uiState = uiState,
                    onCapture = { bitmap ->
                        when (scanMode) {
                            ScanMode.BARCODE -> viewModel.scanBarcode(bitmap)
                            ScanMode.LABEL -> viewModel.scanLabel(bitmap)
                        }
                    },
                    onUseSample = {
                        when (scanMode) {
                            ScanMode.BARCODE -> viewModel.useSampleBarcode()
                            ScanMode.LABEL -> viewModel.useSampleLabel()
                        }
                    }
                )
            } else {
                PermissionContent(
                    onRequestPermission = { cameraPermissionState.launchPermissionRequest() }
                )
            }
        }
    }
}

@Composable
private fun CameraContent(
    scanMode: ScanMode,
    uiState: ScanUiState,
    onCapture: (Bitmap) -> Unit,
    onUseSample: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    val executor = remember { Executors.newSingleThreadExecutor() }
    
    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx)
                val cameraProviderFuture = androidx.camera.lifecycle.ProcessCameraProvider.getInstance(ctx)
                
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    
                    val preview = androidx.camera.core.Preview.Builder().build()
                    preview.setSurfaceProvider(previewView.surfaceProvider)
                    
                    val imageCaptureBuilder = ImageCapture.Builder()
                    imageCapture = imageCaptureBuilder.build()
                    
                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
                    
                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageCapture
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }, executor)
                
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )
        
        // Hint text
        Text(
            text = if (scanMode == ScanMode.BARCODE) {
                stringResource(R.string.scan_barcode_hint)
            } else {
                stringResource(R.string.scan_label_hint)
            },
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(16.dp)
        )
        
        // Controls at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (uiState is ScanUiState.Processing) {
                CircularProgressIndicator()
                Text(stringResource(R.string.scan_analyzing))
            }
            
            FloatingActionButton(
                onClick = {
                    imageCapture?.let { capture ->
                        capture.takePicture(
                            executor,
                            object : ImageCapture.OnImageCapturedCallback() {
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val bitmap = image.toBitmap()
                                    val rotated = bitmap.rotate(image.imageInfo.rotationDegrees.toFloat())
                                    onCapture(rotated)
                                    image.close()
                                }
                                
                                override fun onError(exception: ImageCaptureException) {
                                    exception.printStackTrace()
                                }
                            }
                        )
                    }
                }
            ) {
                Icon(Icons.Default.Camera, contentDescription = stringResource(R.string.capture_button))
            }
            
            OutlinedButton(onClick = onUseSample) {
                Text(stringResource(R.string.use_sample_button))
            }
        }
    }
}

@Composable
private fun PermissionContent(onRequestPermission: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.permission_camera_required),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Button(onClick = onRequestPermission) {
            Text(stringResource(R.string.grant_permission))
        }
    }
}

private fun ImageProxy.toBitmap(): Bitmap {
    val buffer = planes[0].buffer
    val bytes = ByteArray(buffer.remaining())
    buffer.get(bytes)
    return android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
}

private fun Bitmap.rotate(degrees: Float): Bitmap {
    val matrix = Matrix().apply { postRotate(degrees) }
    return Bitmap.createBitmap(this, 0, 0, width, height, matrix, true)
}
