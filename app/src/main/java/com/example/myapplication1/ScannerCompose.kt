package com.example.myapplication1

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> hasCameraPermission = granted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) launcher.launch(Manifest.permission.CAMERA)
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        if (hasCameraPermission) {
            var scannerMode by remember { mutableStateOf(ScannerMode.QR) }
            SmartScannerView(
                mode = scannerMode,
                onCodeScanned = { result ->
                    try {
                        val json = JSONObject(result)
                        if (json.optString("type") == "APP_CONTACT") {
                            val contact = SmartContactItem(name = json.optString("n").uppercase(), email = json.optString("e"), phone = json.optString("p"), dob = json.optString("d"), jobTitle = json.optString("j"), company = json.optString("c"), address = json.optString("a"))
                            viewModel.addContact(contact)
                            Toast.makeText(context, "Đã lưu ${contact.name}!", Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) { }
                },
                onTextScanned = { contact ->
                    viewModel.addContact(contact)
                    Toast.makeText(context, "Đã lưu từ thẻ!", Toast.LENGTH_SHORT).show()
                }
            )
        }

        // DESIGN OVERLAY
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) { }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Quét mã QR", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.1f)) {
                    Icon(Icons.Default.Notifications, null, modifier = Modifier.padding(10.dp), tint = Color.White)
                }
            }

            Spacer(Modifier.weight(1f))

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Align QR Code", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                Text("Place the QR code inside the frame to scan", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            }

            Spacer(Modifier.height(300.dp)) // QR Box space

            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 60.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                ScanActionIcon(Icons.Default.Image, "Gallery")
                Spacer(Modifier.width(40.dp))
                ScanActionIcon(Icons.Default.FlashOn, "Flash")
                Spacer(Modifier.width(40.dp))
                ScanActionIcon(Icons.Default.History, "History")
            }
        }
    }
}

@Composable
fun ScanActionIcon(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(modifier = Modifier.size(56.dp), shape = MaterialTheme.shapes.medium, color = Color.White.copy(alpha = 0.1f)) {
            Icon(icon, null, modifier = Modifier.padding(16.dp), tint = Color.White)
        }
        Spacer(Modifier.height(8.dp))
        Text(label, color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
    }
}

@Composable
fun SmartScannerView(
    mode: ScannerMode = ScannerMode.QR,
    onCodeScanned: (String) -> Unit = {},
    onTextScanned: (SmartContactItem) -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    var hasScanned by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                val previewView = PreviewView(ctx).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                    val barcodeScanner = BarcodeScanning.getClient()
                    val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
                    val imageAnalysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()

                        imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                        if (!hasScanned) {
                            @OptIn(ExperimentalGetImage::class)
                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                if (mode == ScannerMode.QR) {
                                    barcodeScanner.process(image)
                                        .addOnSuccessListener { barcodes ->
                                            barcodes.firstOrNull()?.rawValue?.let { code ->
                                                hasScanned = true
                                                onCodeScanned(code)
                                            }
                                        }
                                } else {
                                    textRecognizer.process(image)
                                        .addOnSuccessListener { visionText ->
                                            if (visionText.text.isNotBlank()) {
                                                val contact = parseBusinessCard(visionText.text)
                                                if (contact.phone.isNotBlank() || contact.email.isNotBlank()) {
                                                    hasScanned = true
                                                    onTextScanned(contact)
                                                }
                                            }
                                        }
                                }
                            }
                        }
                        imageProxy.close()
                    }

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageAnalysis)
                    } catch (e: Exception) { }
                }, ContextCompat.getMainExecutor(ctx))
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )
        QRScannerOverlay(scanColor = EmeraldSecondary)
    }
}

enum class ScannerMode { QR, OCR }

fun parseBusinessCard(rawText: String): SmartContactItem {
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
    return SmartContactItem(name = name.ifBlank { "Liên hệ mới" }, phone = phone, email = email)
}

fun String.containsAny(chars: String): Boolean = chars.any { this.contains(it) }

@Composable
fun QRScannerOverlay(scanColor: Color) {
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
