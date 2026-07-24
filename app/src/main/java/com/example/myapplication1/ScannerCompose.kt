package com.example.myapplication1

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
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
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import org.json.JSONObject
import java.util.UUID

@Composable
fun ScanScreen(viewModel: CardViewModel) {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
        }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            launcher.launch(Manifest.permission.CAMERA)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (hasCameraPermission) {
            var scannerMode by remember { mutableStateOf(ScannerMode.QR) }
            SmartScannerView(
                mode = scannerMode,
                onCodeScanned = { result ->
                    try {
                        val json = JSONObject(result)
                        if (json.optString("type") == "APP_CONTACT") {
                            val contact = SmartContactItem(
                                name = json.optString("n").uppercase(),
                                email = json.optString("e"),
                                phone = json.optString("p"),
                                dob = json.optString("d"),
                                jobTitle = json.optString("j"),
                                company = json.optString("c"),
                                address = json.optString("a")
                            )
                            viewModel.addContact(contact)
                            Toast.makeText(context, "Đã lưu ${contact.name}!", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(context, "Mã QR không hợp lệ", Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Nội dung: $result", Toast.LENGTH_LONG).show()
                    }
                },
                onTextScanned = { contact ->
                    viewModel.addContact(contact)
                    Toast.makeText(context, "Đã lưu từ thẻ!", Toast.LENGTH_SHORT).show()
                }
            )
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Ứng dụng cần quyền Camera để quét mã QR", textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                    Text("Cấp quyền Camera")
                }
            }
        }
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
                val previewView = PreviewView(ctx).apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                }
                val executor = ContextCompat.getMainExecutor(ctx)
                cameraProviderFuture.addListener({
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                    val barcodeScanner = BarcodeScanning.getClient()
                    val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

                    val imageAnalysis = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()

                    @SuppressLint("UnsafeOptInUsageError")
                    imageAnalysis.setAnalyzer(executor) { imageProxy ->
                        if (!hasScanned) {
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
                                        .addOnCompleteListener { imageProxy.close() }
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
                                        .addOnCompleteListener { imageProxy.close() }
                                }
                            } else {
                                imageProxy.close()
                            }
                        } else {
                            imageProxy.close()
                        }
                    }

                    val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA

                    try {
                        cameraProvider.unbindAll()
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageAnalysis
                        )
                    } catch (e: Exception) {
                        Log.e("ScannerView", "Use case binding failed", e)
                    }
                }, executor)
                previewView
            },
            modifier = Modifier.fillMaxSize()
        )

        // Lớp phủ (Overlay)
        val scanColor = MaterialTheme.colorScheme.primary
        QRScannerOverlay(scanColor = scanColor)
    }
}

enum class ScannerMode { QR, OCR }

/**
 * Thuật toán AI bóc tách dữ liệu từ văn bản thô
 */
fun parseBusinessCard(rawText: String): SmartContactItem {
    val lines = rawText.split("\n")
    var name = ""
    var phone = ""
    var email = ""
    val jobName = ""
    val companyName = ""

    val emailRegex = "[a-zA-Z0-9._-]+@[a-z]+\\.+[a-z]+".toRegex()
    val phoneRegex = "(\\+84|0)\\d{9,10}".toRegex()

    lines.forEach { line ->
        val cleanLine = line.trim()
        when {
            emailRegex.containsMatchIn(cleanLine) -> email = emailRegex.find(cleanLine)?.value ?: ""
            phoneRegex.containsMatchIn(cleanLine) -> phone = phoneRegex.find(cleanLine)?.value ?: ""
            name.isBlank() && cleanLine.length in 3..25 && !cleanLine.containsAny("0123456789") -> name = cleanLine
        }
    }

    return SmartContactItem(
        name = name.ifBlank { "Liên hệ mới" },
        phone = phone,
        email = email,
        jobTitle = jobName,
        company = companyName
    )
}

fun String.containsAny(chars: String): Boolean = chars.any { this.contains(it) }

@Suppress("unused")
@Composable
fun QRScannerView(
    @Suppress("unused") onCodeScanned: (String) -> Unit
) {
    SmartScannerView(mode = ScannerMode.QR, onCodeScanned = onCodeScanned)
}

@Composable
fun QRScannerOverlay(scanColor: Color = Color(0xFF3F51B5)) {
    val infiniteTransition = rememberInfiniteTransition(label = "ScanLine")
    val scanLineProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ScanLineProgress"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val boxSize = size.minDimension * 0.7f
        val left = (width - boxSize) / 2
        val top = (height - boxSize) / 2
        val right = left + boxSize
        val bottom = top + boxSize

        // 1. Vẽ lớp phủ tối xung quanh lỗ thủng (khung quét)
        val path = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(left, top, right, bottom),
                    cornerRadius = CornerRadius(20.dp.toPx())
                )
            )
        }
        
        clipPath(path, clipOp = ClipOp.Difference) {
            drawRect(color = Color.Black.copy(alpha = 0.5f))
        }

        // 2. Vẽ 4 góc khung focus
        val strokeWidth = 4.dp.toPx()
        val cornerLength = 40.dp.toPx()
        val cornerRadius = 20.dp.toPx()

        // Góc trên bên trái
        drawPath(
            path = Path().apply {
                moveTo(left, top + cornerLength)
                lineTo(left, top + cornerRadius)
                arcTo(
                    rect = Rect(left, top, left + cornerRadius * 2, top + cornerRadius * 2),
                    startAngleDegrees = 180f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(left + cornerLength, top)
            },
            color = scanColor,
            style = Stroke(width = strokeWidth)
        )

        // Góc trên bên phải
        drawPath(
            path = Path().apply {
                moveTo(right - cornerLength, top)
                lineTo(right - cornerRadius, top)
                arcTo(
                    rect = Rect(right - cornerRadius * 2, top, right, top + cornerRadius * 2),
                    startAngleDegrees = 270f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(right, top + cornerLength)
            },
            color = scanColor,
            style = Stroke(width = strokeWidth)
        )

        // Góc dưới bên phải
        drawPath(
            path = Path().apply {
                moveTo(right, bottom - cornerLength)
                lineTo(right, bottom - cornerRadius)
                arcTo(
                    rect = Rect(right - cornerRadius * 2, bottom - cornerRadius * 2, right, bottom),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(right - cornerLength, bottom)
            },
            color = scanColor,
            style = Stroke(width = strokeWidth)
        )

        // Góc dưới bên trái
        drawPath(
            path = Path().apply {
                moveTo(left + cornerLength, bottom)
                lineTo(left + cornerRadius, bottom)
                arcTo(
                    rect = Rect(left, bottom - cornerRadius * 2, left + cornerRadius * 2, bottom),
                    startAngleDegrees = 90f,
                    sweepAngleDegrees = 90f,
                    forceMoveTo = false
                )
                lineTo(left, bottom - cornerLength)
            },
            color = scanColor,
            style = Stroke(width = strokeWidth)
        )

        // 3. THANH QUÉT CHẠY LÊN XUỐNG
        val lineY = top + (bottom - top) * scanLineProgress
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    scanColor.copy(alpha = 0f),
                    scanColor,
                    scanColor.copy(alpha = 0f)
                )
            ),
            topLeft = Offset(left + 8.dp.toPx(), lineY - 1.dp.toPx()),
            size = androidx.compose.ui.geometry.Size(boxSize - 16.dp.toPx(), 2.dp.toPx())
        )
    }
}
