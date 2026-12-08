package com.marutiinfosoft.halalfoodchecker.ui.screens

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.common.InputImage
import com.marutiinfosoft.halalfoodchecker.R
import com.marutiinfosoft.halalfoodchecker.core.Intents
import com.marutiinfosoft.halalfoodchecker.core.Vision
import kotlinx.coroutines.launch
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

@Composable
fun BarcodeScannerScreen(onBack: () -> Unit, onBarcode: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var askedOnce by rememberSaveable { mutableStateOf(false) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasPermission = granted
        askedOnce = true
    }
    LaunchedEffect(Unit) {
        if (!hasPermission && !askedOnce) permission.launch(Manifest.permission.CAMERA)
    }

    var manual by rememberSaveable { mutableStateOf("") }
    var torch by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var modelMissing by remember { mutableStateOf(false) }
    val delivered = remember { AtomicBoolean(false) }
    val deliver = rememberUpdatedState { code: String ->
        if (delivered.compareAndSet(false, true)) onBarcode(code)
    }

    val gallery = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        busy = true
        scope.launch {
            val code = runCatching { Vision.barcodeFromImage(context, uri) }.getOrNull()
            busy = false
            if (code != null) deliver.value(code)
            else Toast.makeText(context, R.string.no_barcode_in_image, Toast.LENGTH_SHORT).show()
        }
    }

    fun submitManual() {
        val digits = manual.filter { it.isDigit() }
        val valid = com.marutiinfosoft.halalfoodchecker.data.Barcodes.hasValidCheckDigit(digits) ||
            com.marutiinfosoft.halalfoodchecker.data.Barcodes.upcEToUpcA(digits)?.let { com.marutiinfosoft.halalfoodchecker.data.Barcodes.hasValidCheckDigit(it) } == true
        if (valid) deliver.value(digits)
        else Toast.makeText(context, R.string.invalid_barcode, Toast.LENGTH_SHORT).show()
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        if (hasPermission) {
            CameraPreview(
                torch = torch,
                onBarcode = { deliver.value(it) },
                onModelUnavailable = { modelMissing = true },
            )
            ScanFrameOverlay()
        } else {
            Column(
                Modifier.fillMaxSize().padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null, tint = Color.White, modifier = Modifier.size(72.dp))
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.camera_permission_needed), color = Color.White, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    if (askedOnce) Intents.appSettings(context) else permission.launch(Manifest.permission.CAMERA)
                }) { Text(stringResource(if (askedOnce) R.string.open_settings else R.string.grant_permission)) }
            }
        }

        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back), tint = Color.White)
            }
            Spacer(Modifier.weight(1f))
            if (hasPermission) {
                IconButton(onClick = { torch = !torch }) {
                    Icon(if (torch) Icons.Default.FlashOn else Icons.Default.FlashOff, contentDescription = stringResource(R.string.torch), tint = Color.White)
                }
            }
        }

        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().imePadding().navigationBarsPadding(),
        ) {
            if (modelMissing) {
                Text(
                    stringResource(R.string.scanner_unavailable),
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().background(Color(0xCC000000)).padding(12.dp),
                )
            }
            if (hasPermission) {
                Text(
                    stringResource(R.string.barcode_hint),
                    color = Color.White,
                    fontSize = 17.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp),
                )
            }
            Row(
                Modifier.fillMaxWidth().padding(12.dp).background(Color(0xCCB5B5B5), RoundedCornerShape(6.dp)).padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextField(
                    value = manual,
                    onValueChange = { v -> manual = v.filter { it.isDigit() }.take(14) },
                    placeholder = { Text(stringResource(R.string.write_barcode), fontSize = 16.sp) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { submitManual() }),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                    ),
                    textStyle = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = ::submitManual, modifier = Modifier.size(46.dp)) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = stringResource(R.string.search), tint = Color.Black, modifier = Modifier.size(30.dp))
                }
                IconButton(
                    onClick = {
                        try {
                            gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        } catch (_: ActivityNotFoundException) {
                            Toast.makeText(context, R.string.no_app_found, Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.size(46.dp),
                ) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = stringResource(R.string.choose_gallery), tint = Color.Black, modifier = Modifier.size(30.dp))
                }
            }
        }

        if (busy) {
            Box(Modifier.fillMaxSize().background(Color(0x88000000)), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Color.White)
            }
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
@Composable
private fun CameraPreview(torch: Boolean, onBarcode: (String) -> Unit, onModelUnavailable: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val callback by rememberUpdatedState(onBarcode)
    val unavailable by rememberUpdatedState(onModelUnavailable)
    val previewView = remember { PreviewView(context).apply { scaleType = PreviewView.ScaleType.FILL_CENTER } }
    val executor = remember { Executors.newSingleThreadExecutor() }
    var camera by remember { mutableStateOf<androidx.camera.core.Camera?>(null) }

    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var disposed = false
        var provider: ProcessCameraProvider? = null
        var analysisUseCase: ImageAnalysis? = null
        val processing = AtomicBoolean(false)
        providerFuture.addListener({
            if (disposed) return@addListener
            val p = runCatching { providerFuture.get() }.getOrNull() ?: return@addListener
            provider = p
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            // 720p analysis frames resolve small and dense barcodes much better than the 480p default.
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setResolutionSelector(
                    androidx.camera.core.resolutionselector.ResolutionSelector.Builder()
                        .setResolutionStrategy(
                            androidx.camera.core.resolutionselector.ResolutionStrategy(
                                android.util.Size(1280, 720),
                                androidx.camera.core.resolutionselector.ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER,
                            )
                        )
                        .build()
                )
                .build()
            analysisUseCase = analysis
            // A code is accepted after two matching reads so misreads are filtered without resetting on blur frames.
            val lastRead = java.util.concurrent.atomic.AtomicReference<String?>(null)
            analysis.setAnalyzer(executor) { proxy ->
                val media = proxy.image
                if (media == null || !processing.compareAndSet(false, true)) {
                    proxy.close()
                    return@setAnalyzer
                }
                try {
                    val image = InputImage.fromMediaImage(media, proxy.imageInfo.rotationDegrees)
                    Vision.barcodeScanner.process(image)
                        .addOnSuccessListener { codes ->
                            val code = codes.firstNotNullOfOrNull { Vision.productCode(it) }
                            if (code != null && lastRead.getAndSet(code) == code) {
                                ContextCompat.getMainExecutor(context).execute { callback(code) }
                            }
                        }
                        .addOnFailureListener { e ->
                            if (e is MlKitException && e.errorCode == MlKitException.UNAVAILABLE) {
                                ContextCompat.getMainExecutor(context).execute { unavailable() }
                            }
                        }
                        .addOnCompleteListener {
                            processing.set(false)
                            proxy.close()
                        }
                } catch (_: Throwable) {
                    processing.set(false)
                    proxy.close()
                }
            }
            try {
                p.unbindAll()
                camera = p.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
            } catch (_: Exception) {
                // No usable back camera: try any camera, otherwise leave manual entry available.
                runCatching {
                    val selector = if (p.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) CameraSelector.DEFAULT_FRONT_CAMERA else null
                    if (selector != null) camera = p.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                }
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            disposed = true
            analysisUseCase?.clearAnalyzer()
            provider?.unbindAll()
            camera = null
        }
    }
    DisposableEffect(Unit) { onDispose { executor.shutdown() } }

    LaunchedEffect(torch, camera) {
        camera?.let { cam -> if (cam.cameraInfo.hasFlashUnit()) cam.cameraControl.enableTorch(torch) }
    }

    AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
}

/** Dims the preview outside a rounded rectangle where the barcode should be placed. */
@Composable
private fun ScanFrameOverlay() {
    Canvas(
        Modifier.fillMaxSize().graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    ) {
        val w = size.width * 0.78f
        val h = w * 0.62f
        val left = (size.width - w) / 2f
        val top = (size.height - h) / 2f - size.height * 0.04f
        drawRect(Color(0x99000000))
        drawRoundRect(
            Color.Transparent, topLeft = Offset(left, top), size = Size(w, h),
            cornerRadius = CornerRadius(18f, 18f), blendMode = BlendMode.Clear,
        )
        drawRoundRect(
            Color.White.copy(alpha = 0.85f), topLeft = Offset(left, top), size = Size(w, h),
            cornerRadius = CornerRadius(18f, 18f), style = Stroke(width = 4f),
        )
    }
}
