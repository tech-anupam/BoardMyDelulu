package dev.boardmydelulu.anupam.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import dev.boardmydelulu.anupam.data.model.MemeItem
import dev.boardmydelulu.anupam.data.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

object MemeShareUtil {

    suspend fun copyMediaToClipboard(context: Context, meme: MemeItem): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val file = downloadToCache(context, meme)
            val uri = FileProvider.getUriForFile(
                context,
                "dev.boardmydelulu.anupam.fileprovider",
                file
            )
            withContext(Dispatchers.Main) {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newUri(context.contentResolver, meme.title, uri)
                cm.setPrimaryClip(clip)
            }
            if (meme.isAnimated) "GIF/Sticker copied to clipboard!" else "Meme copied to clipboard!"
        }
    }

    fun copyTextToClipboard(context: Context, label: String, text: String) {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    suspend fun shareMedia(context: Context, meme: MemeItem): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val file = downloadToCache(context, meme)
            val uri = FileProvider.getUriForFile(
                context,
                "dev.boardmydelulu.anupam.fileprovider",
                file
            )
            val mime = when {
                file.name.endsWith(".gif", ignoreCase = true) -> "image/gif"
                file.name.endsWith(".webp", ignoreCase = true) -> "image/webp"
                file.name.endsWith(".png", ignoreCase = true) -> "image/png"
                else -> "image/jpeg"
            }
            withContext(Dispatchers.Main) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = mime
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, "${meme.title} — BoardMyDelulu")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(intent, "Share Meme / Sticker").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                })
            }
        }
    }

    suspend fun saveToGallery(context: Context, meme: MemeItem): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cached = downloadToCache(context, meme)
            val ext = cached.extension.ifBlank { "jpg" }
            val mime = when (ext.lowercase()) {
                "gif" -> "image/gif"
                "webp" -> "image/webp"
                "png" -> "image/png"
                else -> "image/jpeg"
            }
            val fileName = "BoardMyDelulu_Meme_${meme.id}.$ext"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, mime)
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/BoardMyDelulu")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IOException("Unable to create gallery item")
                resolver.openOutputStream(uri)?.use { out ->
                    cached.inputStream().use { input -> input.copyTo(out) }
                } ?: throw IOException("Unable to write meme file")
                values.clear()
                values.put(MediaStore.Images.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                "Pictures/BoardMyDelulu/$fileName"
            } else {
                @Suppress("DEPRECATION")
                val dir = File(
                    Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
                    "BoardMyDelulu"
                ).apply { mkdirs() }
                val dest = File(dir, fileName)
                cached.copyTo(dest, overwrite = true)
                dest.absolutePath
            }
        }
    }

    private fun downloadToCache(context: Context, meme: MemeItem): File {
        val dir = File(context.applicationContext.cacheDir, "memes").apply { mkdirs() }
        val urlLower = meme.mediaUrl.lowercase()
        val ext = when {
            urlLower.contains(".gif") -> "gif"
            urlLower.contains(".webp") -> "webp"
            urlLower.contains(".png") -> "png"
            else -> "jpg"
        }
        val destFile = File(dir, "meme_${meme.id}.$ext")
        if (destFile.exists() && destFile.length() > 0L) {
            destFile.setLastModified(System.currentTimeMillis())
            return destFile
        }

        val request = Request.Builder()
            .url(meme.mediaUrl)
            .header("User-Agent", "BoardMyDelulu/2.0 (Android)")
            .build()

        NetworkModule.okHttpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) throw IOException("HTTP ${resp.code}")
            val body = resp.body ?: throw IOException("Empty meme body")
            val temp = File(dir, "meme_${meme.id}.tmp")
            body.byteStream().use { input ->
                FileOutputStream(temp).use { output -> input.copyTo(output) }
            }
            if (temp.length() == 0L) {
                temp.delete()
                throw IOException("Empty download")
            }
            if (destFile.exists()) destFile.delete()
            temp.renameTo(destFile)
            return destFile
        }
    }
}
