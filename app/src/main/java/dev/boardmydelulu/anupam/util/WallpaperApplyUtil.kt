package dev.boardmydelulu.anupam.util

import android.app.WallpaperManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import dev.boardmydelulu.anupam.data.model.Wallpaper
import dev.boardmydelulu.anupam.data.network.NetworkModule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max
import kotlin.math.roundToInt

enum class WallpaperTarget(val label: String, val flag: Int) {
    HOME("Home Screen", WallpaperManager.FLAG_SYSTEM),
    LOCK("Lock Screen", WallpaperManager.FLAG_LOCK),
    BOTH("Home & Lock", WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK)
}

object WallpaperApplyUtil {

    suspend fun applyWallpaper(
        context: Context,
        wallpaper: Wallpaper,
        target: WallpaperTarget
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val file = downloadToCache(context, wallpaper)
            val dm = context.resources.displayMetrics
            val reqWidth = dm.widthPixels.coerceAtLeast(1080)
            val reqHeight = dm.heightPixels.coerceAtLeast(1920)

            val sampled = decodeSampledBitmap(file, reqWidth, reqHeight)
                ?: throw IOException("Failed to decode wallpaper image")

            val fitted = centerCropToScreen(sampled, reqWidth, reqHeight)
            if (fitted !== sampled && !sampled.isRecycled) {
                sampled.recycle()
            }

            val wm = WallpaperManager.getInstance(context.applicationContext)
            wm.setBitmap(fitted, null, true, target.flag)
            if (!fitted.isRecycled) {
                fitted.recycle()
            }
        }
    }

    suspend fun saveWallpaperToGallery(
        context: Context,
        wallpaper: Wallpaper
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val cached = downloadToCache(context, wallpaper)
            val ext = if (wallpaper.fullUrl.endsWith(".png", ignoreCase = true)) "png" else "jpg"
            val mime = if (ext == "png") "image/png" else "image/jpeg"
            val fileName = "BoardMyDelulu_${wallpaper.id}.$ext"

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                    put(MediaStore.Images.Media.MIME_TYPE, mime)
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/BoardMyDelulu")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: throw IOException("Unable to create gallery entry")
                resolver.openOutputStream(uri)?.use { out ->
                    cached.inputStream().use { input -> input.copyTo(out) }
                } ?: throw IOException("Unable to write gallery file")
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

    suspend fun shareWallpaper(context: Context, wallpaper: Wallpaper): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val file = downloadToCache(context, wallpaper)
            val uri = FileProvider.getUriForFile(
                context,
                "dev.boardmydelulu.anupam.fileprovider",
                file
            )
            withContext(Dispatchers.Main) {
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/*"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, "Wallpaper from BoardMyDelulu by Anupam Jha")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(Intent.createChooser(intent, "Share Wallpaper").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                })
            }
        }
    }

    private fun downloadToCache(context: Context, wallpaper: Wallpaper): File {
        val dir = File(context.applicationContext.cacheDir, "wallpapers").apply { mkdirs() }
        val ext = if (wallpaper.fullUrl.endsWith(".png", ignoreCase = true)) "png" else "jpg"
        val destFile = File(dir, "wp_${wallpaper.id}.$ext")
        if (destFile.exists() && destFile.length() > 0L) {
            destFile.setLastModified(System.currentTimeMillis())
            return destFile
        }

        val request = Request.Builder()
            .url(wallpaper.fullUrl)
            .header("User-Agent", "BoardMyDelulu/2.0 (Android)")
            .build()

        NetworkModule.okHttpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("Failed to fetch wallpaper: HTTP ${response.code}")
            }
            val body = response.body ?: throw IOException("Empty wallpaper body")
            val temp = File(dir, "wp_${wallpaper.id}.tmp")
            body.byteStream().use { input ->
                FileOutputStream(temp).use { output -> input.copyTo(output) }
            }
            if (temp.length() == 0L) {
                temp.delete()
                throw IOException("Downloaded wallpaper is empty")
            }
            if (destFile.exists()) destFile.delete()
            temp.renameTo(destFile)
            trimCacheIfNeeded(dir)
            return destFile
        }
    }

    private fun decodeSampledBitmap(file: File, reqWidth: Int, reqHeight: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var inSampleSize = 1
        val maxSide = max(reqWidth, reqHeight) * 2
        while ((bounds.outWidth / inSampleSize) > maxSide || (bounds.outHeight / inSampleSize) > maxSide) {
            inSampleSize *= 2
        }
        val opts = BitmapFactory.Options().apply {
            this.inSampleSize = inSampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeFile(file.absolutePath, opts)
    }

    private fun centerCropToScreen(src: Bitmap, targetWidth: Int, targetHeight: Int): Bitmap {
        val srcW = src.width
        val srcH = src.height
        if (srcW <= 0 || srcH <= 0) return src
        val targetAspect = targetWidth.toFloat() / targetHeight.toFloat()
        val srcAspect = srcW.toFloat() / srcH.toFloat()

        val cropW: Int
        val cropH: Int
        val cropX: Int
        val cropY: Int
        if (srcAspect > targetAspect) {
            cropH = srcH
            cropW = (srcH * targetAspect).roundToInt().coerceAtMost(srcW)
            cropX = (srcW - cropW) / 2
            cropY = 0
        } else {
            cropW = srcW
            cropH = (srcW / targetAspect).roundToInt().coerceAtMost(srcH)
            cropX = 0
            cropY = (srcH - cropH) / 2
        }

        val cropped = Bitmap.createBitmap(src, cropX, cropY, cropW, cropH)
        return if (cropped.width > targetWidth * 1.35f) {
            val scaled = Bitmap.createScaledBitmap(cropped, targetWidth, targetHeight, true)
            if (scaled !== cropped) cropped.recycle()
            scaled
        } else {
            cropped
        }
    }

    private fun trimCacheIfNeeded(dir: File) {
        val maxBytes = 60L * 1024L * 1024L
        val files = dir.listFiles()?.sortedBy { it.lastModified() } ?: return
        var total = files.sumOf { it.length() }
        for (file in files) {
            if (total <= maxBytes) break
            val size = file.length()
            if (file.delete()) total -= size
        }
    }
}
