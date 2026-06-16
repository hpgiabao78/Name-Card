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
import androidx.core.content.FileProvider
import com.example.myapplication1.UserData
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

// ==========================================
// 1. DỊCH VỤ XUẤT THẺ DANH BÀ VCF (VCARD HELPER)
// ==========================================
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
                append("URL;TYPE=").append(link.platform.uppercase()).append(":").append(link.value).append("\n")
            }

            append("END:VCARD")
        }.toString()
    }

    // Gửi vCard an toàn thông qua FileProvider chia sẻ rộng rãi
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
    
    // Sử dụng ZXing engine để phân tích mã vẽ Bitmap 
    fun generateQRCodeBitmap(content: String, size: Int): Bitmap? {
        return try {
            val bitMatrix: BitMatrix = MultiFormatWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                size,
                size
            )
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix[x, y]) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
                }
            }
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
            bitmap
        } catch (e: Exception) {
            Log.e("QRCodeHelper", "Lỗi vẽ mã QR: ${e.message}")
            null
        }
    }

    // Lưu mã QR trực tiếp vào thư viện thiết bị an toàn bảo mật
    fun saveQRCodeToGallery(context: Context, bitmap: Bitmap): Boolean {
        val filename = "TAP_CARD_QR_${System.currentTimeMillis()}.png"
        var fos: OutputStream? = null
        var imageUri: Uri? = null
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
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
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
