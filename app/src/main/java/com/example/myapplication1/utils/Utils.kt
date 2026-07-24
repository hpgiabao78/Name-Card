package com.example.myapplication1.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.core.content.FileProvider
import com.example.myapplication1.UserData
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

import io.github.alexzhirkevich.qrose.QrCodePainter

import io.github.alexzhirkevich.qrose.toImageBitmap


// ==========================================
// 1. DỊCH VỤ XUẤT THẺ DANH BÀ VCF (VCARD HELPER)
// ==========================================
@Suppress("unused")
object VCardHelper {
    
    // Tạo cấu trúc vCard 3.0 tiêu chuẩn
    fun generateVCardString(user: UserData): String {
        return StringBuilder().apply {
            append("BEGIN:VCARD\n")
            append("VERSION:3.0\n")
            append("N:;").append(user.name).append(";;;\n")
            append("FN:").append(user.name).append("\n")
            
            if (user.jobTitle.isNotEmpty()) {
                append("TITLE:").append(user.jobTitle).append("\n")
            }
            if (user.company.isNotEmpty()) {
                append("ORG:").append(user.company).append("\n")
            }
            if (user.phoneNumber.isNotEmpty()) {
                append("TEL;TYPE=CELL,VOICE:").append(user.phoneNumber).append("\n")
            }
            if (user.email.isNotEmpty()) {
                append("EMAIL;TYPE=PREF,INTERNET:").append(user.email).append("\n")
            }
            if (user.address.isNotEmpty()) {
                append("ADR;TYPE=WORK:;;").append(user.address).append(";;;;\n")
            }
            if (user.bio.isNotEmpty()) {
                append("NOTE:").append(user.bio.replace("\n", "\\n")).append("\n")
            }

            // Gán các tài khoản mạng xã hội động
            user.customLinks.forEach { link ->
                // Ánh xạ thành URL ghi chú cho các trình đọc danh bạ gốc dễ diễn giải
                append("URL:").append(link).append("\n")
            }

            append("END:VCARD")
        }.toString()
    }

    // Gửi vCard an toàn thông qua FileProvider chia sẻ rộng rãi
    @Suppress("MemberVisibilityCanBePrivate")
    fun shareVCard(context: Context, user: UserData) {
        try {
            val vCardContent = generateVCardString(user)
            
            // Viết file tạm thời trong hệ thống cache của app
            val cacheFile = File(context.cacheDir, "danh_thiep.vcf")
            FileOutputStream(cacheFile).use { fos ->
                fos.write(vCardContent.toByteArray(Charsets.UTF_8))
            }

            // Đóng URI thông qua FileProvider để chống nổ lỗi bảo mật
            val fileAuthority = "${context.packageName}.fileprovider"
            val fileUri: Uri = FileProvider.getUriForFile(context, fileAuthority, cacheFile)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/vcard"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ thẻ VCF qua"))
        } catch (e: Exception) {
            Log.e("VCardHelper", "Lỗi tạo hoặc gửi tệp: ${e.message}")
            Toast.makeText(context, "Lỗi kết xuất danh thiếp VCF", Toast.LENGTH_SHORT).show()
        }
    }
}

// ==========================================
// 2. KHỞI TẠO VÀ LƯU TRỮ QR CODE (QR CODE HELPER)
// ==========================================
object QRCodeHelper {

    fun generateQRCodeBitmap(content: String, size: Int): ImageBitmap? {
        return try {
            val qrPainter = QrCodePainter(content )
            qrPainter.toImageBitmap(size, size)

        } catch (e: Exception) {
            Log.e("QRCodeHelper", "Lỗi vẽ mã QR: ${e.message}")
            null
        }
    }

    // Lưu mã QR trực tiếp vào thư viện thiết bị an toàn bảo mật
    @Suppress("MemberVisibilityCanBePrivate")
    fun saveQRCodeToGallery(context: Context, imgbitmap: ImageBitmap): Boolean {
        val filename = "TAP_CARD_QR_${System.currentTimeMillis()}.png"
        var fos: OutputStream? = null
        var imageUri: Uri?
        val resolver = context.contentResolver

        try {
            // Android 10 trở lên: Sử dụng Scoped Storage qua MediaStore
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
                // Các thiết bị chạy Android 9 trở xuống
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

            // Quét và làm tươi thư viện danh bạ đối với Android cũ
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q && imageUri != null) {
                val mediaScanIntent = Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE)
                mediaScanIntent.data = imageUri
                context.sendBroadcast(mediaScanIntent)
            }

            return true
        } catch (e: Exception) {
            Log.e("QRCodeHelper", "Lỗi lưu file ảnh mã: ${e.message}")
            return false
        }
    }
}
