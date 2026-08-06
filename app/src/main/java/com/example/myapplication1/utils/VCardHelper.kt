package com.example.myapplication1.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.myapplication1.data.model.UserData
import java.io.File
import java.io.FileOutputStream

/**
 * Service to export business card as VCF (vCard)
 */
object VCardHelper {
    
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

            user.customLinks.forEach { link ->
                append("URL:").append(link).append("\n")
            }

            append("END:VCARD")
        }.toString()
    }

    fun shareVCard(context: Context, user: UserData) {
        try {
            val vCardContent = generateVCardString(user)
            val cacheFile = File(context.cacheDir, "danh_thiep.vcf")
            FileOutputStream(cacheFile).use { fos ->
                fos.write(vCardContent.toByteArray(Charsets.UTF_8))
            }

            val fileAuthority = "${context.packageName}.fileprovider"
            val fileUri: Uri = FileProvider.getUriForFile(context, fileAuthority, cacheFile)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/vcard"
                putExtra(Intent.EXTRA_STREAM, fileUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ thẻ VCF qua"))
        } catch (e: Exception) {
            Log.e("VCardHelper", "Error creating or sending file: ${e.message}")
            Toast.makeText(context, "Lỗi kết xuất danh thiếp VCF", Toast.LENGTH_SHORT).show()
        }
    }
}
