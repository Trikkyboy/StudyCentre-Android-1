package com.studycentre.app.util

import android.content.Context
import android.net.Uri
import java.io.File
import java.util.UUID

object FileUtils {

    /** Copies content from a picked Uri into the app's private files dir and returns the new path. */
    fun copyToAppStorage(context: Context, uri: Uri, subDir: String): String? {
        return try {
            val dir = File(context.filesDir, subDir).apply { mkdirs() }
            val extension = guessExtension(context, uri)
            val destFile = File(dir, "${UUID.randomUUID()}.$extension")
            context.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            }
            destFile.absolutePath
        } catch (e: Exception) {
            null
        }
    }

    private fun guessExtension(context: Context, uri: Uri): String {
        val type = context.contentResolver.getType(uri) ?: return "dat"
        return when {
            type.contains("pdf") -> "pdf"
            type.contains("png") -> "png"
            type.contains("jpeg") || type.contains("jpg") -> "jpg"
            else -> "dat"
        }
    }
}
