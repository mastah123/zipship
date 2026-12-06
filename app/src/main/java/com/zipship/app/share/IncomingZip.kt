package com.zipship.app.share

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import java.io.File
import java.io.IOException
import java.util.UUID

/** A private copy of a received zip, plus where it came from. */
data class IncomingZip(val file: File, val name: String, val source: Uri)

object IncomingZips {
    private const val MAX_SIZE = 500L * 1024 * 1024

    private fun directory(context: Context) = File(context.cacheDir, "incoming")

    fun clearAll(context: Context) {
        directory(context).listFiles()?.forEach { it.delete() }
    }

    fun copy(context: Context, source: Uri): IncomingZip {
        val name = displayName(context, source)
        val target = File(directory(context).apply { mkdirs() }, "${UUID.randomUUID()}.zip")
        try {
            val input = context.contentResolver.openInputStream(source) ?: throw IOException("Couldn't open the file.")
            input.use { stream ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var total = 0L
                    while (true) {
                        val count = stream.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > MAX_SIZE) throw IOException("The zip is larger than 500 MB.")
                        output.write(buffer, 0, count)
                    }
                }
            }
        } catch (e: Exception) {
            target.delete()
            throw e
        }
        return IncomingZip(target, name, source)
    }

    /** Returns false when Android does not allow deleting the original. */
    fun deleteOriginal(context: Context, zip: IncomingZip): Boolean = runCatching {
        if (DocumentsContract.isDocumentUri(context, zip.source)) {
            DocumentsContract.deleteDocument(context.contentResolver, zip.source)
        } else {
            context.contentResolver.delete(zip.source, null, null) > 0
        }
    }.getOrDefault(false)

    private fun displayName(context: Context, uri: Uri): String = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
            if (it.moveToFirst()) it.getString(0) else null
        }
    }.getOrNull() ?: "shared.zip"
}
