package com.example.myapplication1.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import io.github.alexzhirkevich.qrose.QrCodePainter
import io.github.alexzhirkevich.qrose.toImageBitmap
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

/**
 * Helper to generate and save QR Codes
 */
object QRCodeHelper {

    fun generateQRCodeBitmap(content: String, size: Int): ImageBitmap? {
        return try {
            val qrPainter = QrCodePainter(content)
            qrPainter.toImageBitmap(size, size)
        } catch (e: Exception) {
            Log.e("QRCodeHelper", "Error drawing QR: ${e.message}")
            null
        }
    }

    fun saveQRCodeToGallery(context: Context, imgbitmap: ImageBitmap): Boolean {
        val filename = "TAP_CARD_QR_${System.currentTimeMillis()}.png"
        var fos: OutputStream? = null
        var imageUri: Uri?
        val resolver = context.contentResolver

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val contentValues = android.content.ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                    put(MediaStore.MediaColumns.MIME_TYPE, "image/png")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/TapCardQR")
                }
                imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
                if (imageUri != null) {
                    fos = resolver.openOutputStream(imageUri)
                }
            } else {
                val imagesDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES).toString()
                val targetDir = File(imagesDir, "TapCardQR").apply { if (!exists()) mkdirs() }
                val file = File(targetDir, filename)
                fos = FileOutputStream(file)
                imageUri = Uri.fromFile(file)
            }

            fos?.use {
                val bitmap = imgbitmap.asAndroidBitmap()
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, fos)
            }

            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && imageUri != null) {
                val mediaScanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                mediaScanIntent.data = imageUri
                context.sendBroadcast(mediaScanIntent)
            }

            return true
        } catch (e: Exception) {
            Log.e("QRCodeHelper", "Error saving image: ${e.message}")
            return false
        }
    }
}
