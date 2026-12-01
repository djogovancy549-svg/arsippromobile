package com.example.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class PickedFilePayload(
    val fileName: String,
    val mimeType: String,
    val base64Content: String,
    val sizeBytes: Long
)

object FileHelper {
    private const val MAX_FILE_BYTES = 10L * 1024L * 1024L

    suspend fun readUriForUpload(context: Context, uri: Uri): Result<PickedFilePayload> =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val mime = resolver.getType(uri) ?: "application/octet-stream"
                var fileName = "dokumen_${System.currentTimeMillis()}"
                var reportedSize = -1L

                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIdx >= 0) fileName = cursor.getString(nameIdx) ?: fileName
                        if (sizeIdx >= 0) reportedSize = cursor.getLong(sizeIdx)
                    }
                }

                if (reportedSize > MAX_FILE_BYTES) {
                    throw IllegalArgumentException("Ukuran berkas melebihi batas maksimal 10 MB.")
                }

                val bytes = resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: throw IllegalStateException("Tidak dapat membaca berkas yang dipilih.")

                if (bytes.isEmpty()) {
                    throw IllegalArgumentException("Berkas kosong tidak dapat diunggah.")
                }
                if (bytes.size > MAX_FILE_BYTES) {
                    throw IllegalArgumentException("Ukuran berkas melebihi batas maksimal 10 MB.")
                }

                val b64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                PickedFilePayload(
                    fileName = fileName,
                    mimeType = mime,
                    base64Content = b64,
                    sizeBytes = bytes.size.toLong()
                )
            }
        }

    suspend fun writeBytesToUri(context: Context, uri: Uri, base64Content: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val bytes = Base64.decode(base64Content, Base64.DEFAULT)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(bytes)
                    out.flush()
                } ?: throw IllegalStateException("Tidak dapat menyimpan berkas ke lokasi tujuan.")
            }
        }
}
