package com.example.util

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

/**
 * Helper to share generated HTML/SVG/text files cleanly using FileProvider (zero storage permission).
 */
object WebFileExportUtils {

    fun shareFile(
        context: Context,
        filename: String,
        content: String,
        mimeType: String = "text/html",
        chooserTitle: String = "Share Web File"
    ) {
        try {
            val dir = File(context.cacheDir, "web_exports").apply { mkdirs() }
            val safeName = filename.replace(Regex("[^a-zA-Z0-9._-]"), "_")
            val file = File(dir, safeName)
            FileOutputStream(file).use { it.write(content.toByteArray(Charsets.UTF_8)) }

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, safeName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, chooserTitle))
        } catch (e: Exception) {
            Toast.makeText(context, "Could not share file: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
