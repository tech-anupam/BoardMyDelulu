package dev.boardmydelulu.anupam.util

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.media.MediaScannerConnection
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class RingtoneKind(
    val managerType: Int,
    val label: String,
    val suffix: String,
    val relativeDir: String
) {
    CALL_RINGTONE(
        managerType = RingtoneManager.TYPE_RINGTONE,
        label = "Call Ringtone",
        suffix = "ring",
        relativeDir = "${Environment.DIRECTORY_RINGTONES}/BoardMyDelulu"
    ),
    NOTIFICATION(
        managerType = RingtoneManager.TYPE_NOTIFICATION,
        label = "Notification Sound",
        suffix = "notif",
        relativeDir = "${Environment.DIRECTORY_NOTIFICATIONS}/BoardMyDelulu"
    )
}

private data class PendingRingtoneRequest(
    val mp3UrlOrUri: String,
    val title: String,
    val kind: RingtoneKind,
    val isLocalUri: Boolean
)

/**
 * Sets any soundboard MP3 directly as the device Call Ringtone or Notification Sound.
 */
object RingtoneUtil {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    @Volatile
    private var pendingRequest: PendingRingtoneRequest? = null

    fun applySound(
        context: Context,
        mp3UrlOrUri: String,
        title: String,
        kind: RingtoneKind,
        isLocalUri: Boolean = false
    ) {
        val appContext = context.applicationContext
        if (!Settings.System.canWrite(appContext)) {
            pendingRequest = PendingRingtoneRequest(mp3UrlOrUri, title, kind, isLocalUri)
            Toast.makeText(
                appContext,
                "Enable 'Modify system settings' to set ${kind.label}",
                Toast.LENGTH_LONG
            ).show()
            val intent = Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:${appContext.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(intent) }
                .onFailure {
                    pendingRequest = null
                    Toast.makeText(appContext, "Open Settings to allow modifying system settings", Toast.LENGTH_SHORT).show()
                }
            return
        }

        pendingRequest = null
        Toast.makeText(appContext, "Setting ${kind.label}...", Toast.LENGTH_SHORT).show()

        scope.launch {
            val result = withContext(Dispatchers.IO) {
                applySoundBlocking(appContext, mp3UrlOrUri, title, kind, isLocalUri)
            }
            result.fold(
                onSuccess = { outcome ->
                    when (outcome) {
                        is ApplyOutcome.Applied -> {
                            Toast.makeText(
                                appContext,
                                "${kind.label} set to ${outcome.displayTitle}!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                        is ApplyOutcome.OpenPicker -> {
                            val pickerIntent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, kind.managerType)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select ${kind.label}")
                                putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, outcome.uri)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            runCatching { context.startActivity(pickerIntent) }
                        }
                    }
                },
                onFailure = { err ->
                    Toast.makeText(
                        appContext,
                        "Could not set ${kind.label}: ${err.message ?: "error"}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }

    fun resumePendingIfPermitted(context: Context) {
        val pending = pendingRequest ?: return
        if (Settings.System.canWrite(context.applicationContext)) {
            pendingRequest = null
            applySound(
                context = context,
                mp3UrlOrUri = pending.mp3UrlOrUri,
                title = pending.title,
                kind = pending.kind,
                isLocalUri = pending.isLocalUri
            )
        }
    }

    private sealed interface ApplyOutcome {
        data class Applied(val displayTitle: String) : ApplyOutcome
        data class OpenPicker(val uri: Uri) : ApplyOutcome
    }

    private fun applySoundBlocking(
        context: Context,
        mp3UrlOrUri: String,
        title: String,
        kind: RingtoneKind,
        isLocalUri: Boolean
    ): Result<ApplyOutcome> = runCatching {
        val audioBytes = readAudioBytes(context, mp3UrlOrUri, isLocalUri)
            ?: throw IllegalStateException("Audio download failed")
        if (audioBytes.size < 128) {
            throw IllegalStateException("Invalid audio file")
        }

        val displayTitle = title.trim().ifBlank { "BoardMyDelulu Sound" }
        val safeBase = displayTitle
            .replace(Regex("[^a-zA-Z0-9._ -]"), "")
            .trim()
            .replace(Regex("\\s+"), "_")
            .take(44)
            .ifBlank { "sound" }
        val fileName = "${safeBase}_${kind.suffix}.mp3"

        val mediaUri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            insertAudioMediaStoreQPlus(context, fileName, displayTitle, kind, audioBytes)
        } else {
            insertAudioLegacy(context, fileName, displayTitle, kind, audioBytes)
        } ?: throw IllegalStateException("Could not save tone to MediaStore")

        try {
            RingtoneManager.setActualDefaultRingtoneUri(context, kind.managerType, mediaUri)
            ApplyOutcome.Applied(displayTitle)
        } catch (_: SecurityException) {
            ApplyOutcome.OpenPicker(mediaUri)
        } catch (_: IllegalArgumentException) {
            ApplyOutcome.OpenPicker(mediaUri)
        }
    }

    private fun readAudioBytes(context: Context, mp3UrlOrUri: String, isLocalUri: Boolean): ByteArray? {
        if (isLocalUri) {
            return runCatching {
                context.contentResolver.openInputStream(Uri.parse(mp3UrlOrUri))?.use { it.readBytes() }
            }.getOrNull()
        }
        val cachedFile = SoundPlayer.getOrDownloadCachedFile(context, mp3UrlOrUri) ?: return null
        return runCatching { cachedFile.readBytes() }.getOrNull()
    }

    private fun insertAudioMediaStoreQPlus(
        context: Context,
        fileName: String,
        displayTitle: String,
        kind: RingtoneKind,
        bytes: ByteArray
    ): Uri? {
        val resolver = context.contentResolver
        val collection = MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

        // Reuse or clean up an existing entry with the same name in our folder so we avoid (1)/(2) clutter.
        findExistingMediaStoreUri(context, collection, fileName, kind)?.let { existingUri ->
            val deleted = runCatching { resolver.delete(existingUri, null, null) > 0 }.getOrDefault(false)
            if (!deleted) {
                // If already stored cleanly in MediaStore, verify readable & return it.
                val hasData = runCatching {
                    resolver.openInputStream(existingUri)?.use { it.read() != -1 } ?: false
                }.getOrDefault(false)
                if (hasData) return existingUri
            }
        }

        val values = ContentValues().apply {
            put(MediaStore.Audio.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Audio.Media.TITLE, displayTitle)
            put(MediaStore.Audio.Media.ARTIST, "BoardMyDelulu")
            put(MediaStore.Audio.Media.MIME_TYPE, "audio/mpeg")
            put(MediaStore.Audio.Media.RELATIVE_PATH, kind.relativeDir)
            put(MediaStore.Audio.Media.IS_RINGTONE, if (kind == RingtoneKind.CALL_RINGTONE) 1 else 0)
            put(MediaStore.Audio.Media.IS_NOTIFICATION, if (kind == RingtoneKind.NOTIFICATION) 1 else 0)
            put(MediaStore.Audio.Media.IS_ALARM, 0)
            put(MediaStore.Audio.Media.IS_MUSIC, 0)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val uri = resolver.insert(collection, values) ?: return null
        try {
            resolver.openOutputStream(uri, "wt")?.use { out ->
                out.write(bytes)
                out.flush()
            } ?: throw IllegalStateException("Cannot open audio output stream")

            val publishValues = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            resolver.update(uri, publishValues, null, null)
            return uri
        } catch (e: Exception) {
            runCatching { resolver.delete(uri, null, null) }
            throw e
        }
    }

    private fun findExistingMediaStoreUri(
        context: Context,
        collection: Uri,
        fileName: String,
        kind: RingtoneKind
    ): Uri? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return null
        val projection = arrayOf(MediaStore.Audio.Media._ID)
        val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ? AND ${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
        val args = arrayOf(fileName, "${kind.relativeDir}%")
        return runCatching {
            context.contentResolver.query(collection, projection, selection, args, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID))
                    ContentUris.withAppendedId(collection, id)
                } else null
            }
        }.getOrNull()
    }

    @Suppress("DEPRECATION")
    private fun insertAudioLegacy(
        context: Context,
        fileName: String,
        displayTitle: String,
        kind: RingtoneKind,
        bytes: ByteArray
    ): Uri? {
        val baseType = if (kind == RingtoneKind.CALL_RINGTONE) {
            Environment.DIRECTORY_RINGTONES
        } else {
            Environment.DIRECTORY_NOTIFICATIONS
        }
        val dir = File(Environment.getExternalStoragePublicDirectory(baseType), "BoardMyDelulu").apply {
            mkdirs()
        }
        val file = File(dir, fileName)
        FileOutputStream(file).use { out ->
            out.write(bytes)
            out.flush()
        }

        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DATA, file.absolutePath)
            put(MediaStore.MediaColumns.TITLE, displayTitle)
            put(MediaStore.MediaColumns.MIME_TYPE, "audio/mpeg")
            put(MediaStore.Audio.Media.ARTIST, "BoardMyDelulu")
            put(MediaStore.Audio.Media.IS_RINGTONE, kind == RingtoneKind.CALL_RINGTONE)
            put(MediaStore.Audio.Media.IS_NOTIFICATION, kind == RingtoneKind.NOTIFICATION)
            put(MediaStore.Audio.Media.IS_ALARM, false)
            put(MediaStore.Audio.Media.IS_MUSIC, false)
        }

        val collection = MediaStore.Audio.Media.getContentUriForPath(file.absolutePath)
            ?: MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        runCatching {
            context.contentResolver.delete(
                collection,
                "${MediaStore.MediaColumns.DATA} = ?",
                arrayOf(file.absolutePath)
            )
        }
        val inserted = context.contentResolver.insert(collection, values)
        if (inserted != null) return inserted

        MediaScannerConnection.scanFile(context, arrayOf(file.absolutePath), arrayOf("audio/mpeg"), null)
        return Uri.fromFile(file)
    }
}
