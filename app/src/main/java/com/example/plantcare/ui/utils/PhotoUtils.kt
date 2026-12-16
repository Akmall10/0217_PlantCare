package com.example.plantcare.ui.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object PhotoUtils {
    fun saveCompressedPhoto(context: Context, uri: Uri): String? {
        try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()

            // Max dimension 1280px (FIL-02)
            val maxDim = 1280
            val width = originalBitmap.width
            val height = originalBitmap.height
            var targetWidth = width
            var targetHeight = height

            if (width > maxDim || height > maxDim) {
                if (width > height) {
                    targetWidth = maxDim
                    targetHeight = (maxDim.toFloat() / width * height).toInt()
                } else {
                    targetHeight = maxDim
                    targetWidth = (maxDim.toFloat() / height * width).toInt()
                }
            }

            val resizedBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)

            val jurnalDir = File(context.filesDir, "jurnal")
            if (!jurnalDir.exists()) {
                jurnalDir.mkdirs()
            }

            val fileName = "jurnal_${UUID.randomUUID()}.jpg"
            val file = File(jurnalDir, fileName)
            val outputStream = FileOutputStream(file)

            // Compress JPEG quality 80 (FIL-02)
            resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 80, outputStream)
            outputStream.flush()
            outputStream.close()

            return file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    fun deletePhotoFile(filePath: String?) {
        if (!filePath.isNullOrEmpty()) {
            try {
                val file = File(filePath)
                if (file.exists()) {
                    file.delete()
                }
            } catch (_: Exception) {}
        }
    }
}
