package com.example.dailyplanner.helper

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

object ProofPhotoHelper {

    fun createPhotoFile(context: Context, taskId: Int): File {
        val fileName = "proof_task_${taskId}_${System.currentTimeMillis()}.jpg"
        return File(context.filesDir, fileName)
    }

    fun getFileUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun copyToInternalStorage(
        context: Context,
        uri: Uri,
        taskId: Int
    ): String? {
        return try {
            val destFile = createPhotoFile(context, taskId)
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            } ?: return null
            destFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deleteLocalFile(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        } catch (_: Exception) {
            // Abaikan error hapus file lokal agar tidak mengganggu alur utama
        }
    }
}
