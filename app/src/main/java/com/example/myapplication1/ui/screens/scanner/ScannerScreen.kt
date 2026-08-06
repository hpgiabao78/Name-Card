package com.example.myapplication1.ui.screens.scanner

import android.annotation.SuppressLint
import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.myapplication1.data.model.ScanHistoryItem
import com.example.myapplication1.data.model.UserCard
import com.example.myapplication1.domain.recommendation.CategoryClassifier
import com.example.myapplication1.domain.recommendation.JobVectorizer
import com.example.myapplication1.ui.theme.EmeraldSecondary
import com.example.myapplication1.ui.viewmodel.CardViewModel
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import org.json.JSONObject

@Composable
fun ScanScreen(viewModel: CardViewModel) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    
    var flashOn by remember { mutableStateOf(false) }
    var hasFlash by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }
    var scannerMode by remember { mutableStateOf(ScannerMode.QR) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                val image = InputImage.fromFilePath(context, it)
                processInputImage(
                    image = image,
                    mode = scannerMode,
                    onSuccess = { result ->
                        if (result is String) {
                            handleScanResult(result, viewModel, context)
                        } else if (result is UserCard) {
                            handleContactResult(result, viewModel, context)
                        }
                    },
                    onFailure = {
                        Toast.makeText(context, "Không nhận diện được mã/thẻ trong ảnh này", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    )

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            SmartScannerView(
                mode = scannerMode,
                isFlashOn = flashOn,
                onFlashAvailabilityChanged = { hasFlash = it },
                onCodeScanned = { result ->
                    handleScanResult(result, viewModel, context)
                },
                onTextScanned = { contact ->
                    handleContactResult(contact, viewModel, context)
                }
            )
        }

        // DESIGN OVERLAY
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { /* Back */ }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (scannerMode == ScannerMode.QR) "Quét mã QR" else "Quét danh thiếp", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                IconButton(onClick = { 
                    scannerMode = if (scannerMode == ScannerMode.QR) ScannerMode.OCR else ScannerMode.QR 
                }) {
                    Icon(if (scannerMode == ScannerMode.QR) Icons.Default.ContactPage else Icons.Default.QrCode, null, tint = Color.White)
                }
            }

            Spacer(Modifier.weight(1f))

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text(if (scannerMode == ScannerMode.QR) "Align QR Code" else "Align Business Card", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text("Place it inside the frame to scan", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }

            Spacer(Modifier.height(300.dp)) // QR Box space

            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 60.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                ScanActionIcon(Icons.Default.Image, "Gallery", onClick = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                })
                Spacer(Modifier.width(40.dp))
                ScanActionIcon(
                    icon = if (flashOn) Icons.Default.FlashOn else Icons.Default.FlashOff, 
                    label = "Flash",
                    enabled = hasFlash,
                    onClick = { flashOn = !flashOn }
                )
                Spacer(Modifier.width(40.dp))
                ScanActionIcon(Icons.Default.History, "History", onClick = { showHistory = true })
            }
        }
    }

    if (showHistory) {
        ScanHistoryDialog(viewModel, onDismiss = { showHistory = false })
    }
}

private fun handleScanResult(result: String, viewModel: CardViewModel, context: android.content.Context) {
    try {
        val json = JSONObject(result)
        if (json.optString("type") == "APP_CONTACT") {
            val contact = UserCard(
                id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
                name = json.optString("n").uppercase(), 
                email = json.optString("e"), 
                phone = json.optString("p"), 
                dob = json.optString("d"), 
                jobTitle = json.optString("j"), 
                company = json.optString("c"), 
                location = json.optString("a"),
                category = CategoryClassifier.classify(json.optString("j")),
                tfidfVector = JobVectorizer.getVectorForJob(json.optString("j"))
            )
            viewModel.addContact(contact)
            viewModel.addScanHistory(ScanHistoryItem(type = "QR", name = contact.name, rawContent = result))
            Toast.makeText(context, "Đã lưu ${contact.name}!", Toast.LENGTH_LONG).show()
        } else {
            viewModel.addScanHistory(ScanHistoryItem(type = "QR", name = result.take(20), rawContent = result))
        }
    } catch (e: Exception) {
        viewModel.addScanHistory(ScanHistoryItem(type = "QR", name = result.take(20), rawContent = result))
    }
}

private fun handleContactResult(contact: UserCard, viewModel: CardViewModel, context: android.content.Context) {
    viewModel.addContact(contact)
    viewModel.addScanHistory(ScanHistoryItem(type = "OCR", name = contact.name, rawContent = contact.phone))
    Toast.makeText(context, "Đã lưu từ thẻ!", Toast.LENGTH_SHORT).show()
}

@Composable
private fun ScanHistoryDialog(viewModel: CardViewModel, onDismiss: () -> Unit) {
    val history by viewModel.scanHistory.collectAsState()
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { 
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Text("Lịch sử quét", modifier = Modifier.weight(1f))
                if (history.isNotEmpty()) {
                    TextButton(onClick = { viewModel.clearScanHistory() }) {
                        Text("Xoá tất cả", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        text = {
            if (history.isEmpty()) {
                Box(Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
                    Text("Chưa có lịch sử", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                }
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 400.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(history) { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Icon(
                                if (item.type == "QR") Icons.Default.QrCode else Icons.Default.ContactPage,
                                null,
                                modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(
                                    DateUtils.getRelativeTimeSpanString(item.timestamp).toString(),
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                            IconButton(onClick = { viewModel.deleteScanHistoryItem(item.id) }) {
                                Icon(Icons.Default.Delete, null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("Đóng") }
        }
    )
}

@Composable
private fun ScanActionIcon(
    icon: ImageVector, 
    label: String, 
    onClick: () -> Unit = {}, 
    enabled: Boolean = true
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(enabled = enabled) { onClick() }
    ) {
        Surface(
            modifier = Modifier.size(56.dp), 
            shape = MaterialTheme.shapes.medium, 
            color = if (enabled) Color.White.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f)
        ) {
            Icon(
                icon, 
                null, 
                modifier = Modifier.padding(16.dp), 
                tint = if (enabled) Color.White else Color.White.copy(alpha = 0.3f)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            label, 
            color = if (enabled) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.2f), 
            fontSize = 10.sp
        )
    }
}

@SuppressLint("UnsafeOptInUsageError")
@Composable
fun SmartScannerView(
    mode: ScannerMode = ScannerMode.QR,
    isFlashOn: Boolean = false,
    onFlashAvailabilityChanged: (Boolean) -> Unit = {},
    onCodeScanned: (String) -> Unit = {},
    onTextScanned: (UserCard) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var hasScanned by remember { mutableStateOf(false) }
    var camera by remember { mutableStateOf<Camera?>(null) }
    val cameraExecutor = remember { java.util.concurrent.Executors.newSingleThreadExecutor() }

    // Torch control
    LaunchedEffect(isFlashOn, camera) {
        if (camera?.cameraInfo?.hasFlashUnit() == true) {
            camera?.cameraControl?.enableTorch(isFlashOn)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    imageAnalysis.setAnalyzer(cameraExecutor) { imageProxy ->
                        if (!hasScanned) {
                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                processInputImage(
                                    image = image,
                                    mode = mode,
                                    onSuccess = { result ->
                                        if (result is String) {
                                            hasScanned = true
                                            onCodeScanned(result)
                                        } else if (result is UserCard) {
                                            hasScanned = true
                                            onTextScanned(result)
                                        }
                                    },
                                    onFailure = { }
                                )
                            }
                        }
                        imageProxy.close()
                    }

                    try {
                        cameraProvider.unbindAll()
                        camera = cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalysis)
                        onFlashAvailabilityChanged(camera?.cameraInfo?.hasFlashUnit() ?: false)
                    } catch (e: Exception) { }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )
        QRScannerOverlay(scanColor = EmeraldSecondary)
    }

    // Ensure flash is off when leaving and executor is shutdown
    DisposableEffect(Unit) {
        onDispose {
            camera?.cameraControl?.enableTorch(false)
            cameraExecutor.shutdown()
        }
    }
}

fun processInputImage(
    image: InputImage,
    mode: ScannerMode,
    onSuccess: (Any) -> Unit,
    onFailure: (Exception) -> Unit
) {
    if (mode == ScannerMode.QR) {
        val barcodeScanner = BarcodeScanning.getClient()
        barcodeScanner.process(image)
            .addOnSuccessListener { barcodes ->
                barcodes.firstOrNull()?.rawValue?.let { code ->
                    onSuccess(code)
                } ?: onFailure(Exception("No QR found"))
            }
            .addOnFailureListener { onFailure(it) }
    } else {
        val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        textRecognizer.process(image)
            .addOnSuccessListener { visionText ->
                if (visionText.text.isNotBlank()) {
                    val contact = parseBusinessCard(visionText.text)
                    if (contact.phone.isNotBlank() || contact.email.isNotBlank()) {
                        onSuccess(contact)
                    } else onFailure(Exception("No contact info found"))
                } else onFailure(Exception("No text found"))
            }
            .addOnFailureListener { onFailure(it) }
    }
}

enum class ScannerMode { QR, OCR }

fun parseBusinessCard(rawText: String): UserCard {
    val lines = rawText.split("\n")
    var name = ""
    var phone = ""
    var email = ""
    val emailRegex = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+".toRegex()
    val phoneRegex = "(\\+84|0)\\d{9,10}".toRegex()

    lines.forEach { line ->
        val cleanLine = line.trim()
            when {
                emailRegex.containsMatchIn(cleanLine) -> email = emailRegex.find(cleanLine)?.value ?: ""
                phoneRegex.containsMatchIn(cleanLine) -> phone = phoneRegex.find(cleanLine)?.value ?: ""
                (name.isBlank() && cleanLine.length in 3..25 && !cleanLine.containsAny("0123456789")) -> name = cleanLine
            }
    }
    return UserCard(
        id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt(),
        name = name.ifBlank { "Liên hệ mới" }, 
        phone = phone, 
        email = email,
        jobTitle = "Chưa cập nhật",
        location = "Chưa cập nhật",
        company = "Chưa cập nhật",
        tfidfVector = JobVectorizer.getVectorForJob("Chưa cập nhật")
    )
}

fun String.containsAny(chars: String): Boolean = chars.any { this.contains(it) }

@Composable
private fun QRScannerOverlay(scanColor: Color) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val boxSize = size.minDimension * 0.7f
        val left = (size.width - boxSize) / 2
        val top = (size.height - boxSize) / 2
        val right = left + boxSize
        val bottom = top + boxSize

        clipPath(Path().apply { addRoundRect(RoundRect(rect = Rect(left, top, right, bottom), cornerRadius = CornerRadius(24.dp.toPx()))) }, clipOp = ClipOp.Difference) {
            drawRect(color = Color.Black.copy(alpha = 0.7f))
        }

        val strokeWidth = 4.dp.toPx()
        val cornerLen = 40.dp.toPx()
        val radius = 24.dp.toPx()

        drawPath(Path().apply { moveTo(left, top + cornerLen); lineTo(left, top + radius); arcTo(Rect(left, top, left + radius * 2, top + radius * 2), 180f, 90f, false); lineTo(left + cornerLen, top) }, color = scanColor, style = Stroke(width = strokeWidth))
        drawPath(Path().apply { moveTo(right - cornerLen, top); lineTo(right - radius, top); arcTo(Rect(right - radius * 2, top, right, top + radius * 2), 270f, 90f, false); lineTo(right, top + cornerLen) }, color = scanColor, style = Stroke(width = strokeWidth))
        drawPath(Path().apply { moveTo(right, bottom - cornerLen); lineTo(right, bottom - radius); arcTo(Rect(right - radius * 2, bottom - radius * 2, right, bottom), 0f, 90f, false); lineTo(right - cornerLen, bottom) }, color = scanColor, style = Stroke(width = strokeWidth))
        drawPath(Path().apply { moveTo(left + cornerLen, bottom); lineTo(left + radius, bottom); arcTo(Rect(left, bottom - radius * 2, left + radius * 2, bottom), 90f, 90f, false); lineTo(left, bottom - cornerLen) }, color = scanColor, style = Stroke(width = strokeWidth))
    }
}
