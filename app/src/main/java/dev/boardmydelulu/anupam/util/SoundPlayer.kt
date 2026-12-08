package dev.boardmydelulu.anupam.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.net.Uri
import dev.boardmydelulu.anupam.data.network.NetworkModule
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicInteger

object SoundPlayer {

    private const val MAX_SOUND_CACHE_BYTES = 45L * 1024L * 1024L

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var playJob: Job? = null
    private val playToken = AtomicInteger(0)

    private var mediaPlayer: MediaPlayer? = null
    private var audioManager: AudioManager? = null
    private var focusRequest: AudioFocusRequest? = null
    private var appContextRef: Context? = null

    @Volatile
    var backgroundPlaybackEnabled: Boolean = true

    private val _playingSoundId = MutableStateFlow<String?>(null)
    val playingSoundId: StateFlow<String?> = _playingSoundId

    private val _playingSoundTitle = MutableStateFlow<String?>(null)
    val playingSoundTitle: StateFlow<String?> = _playingSoundTitle

    private val _bufferingSoundId = MutableStateFlow<String?>(null)
    val bufferingSoundId: StateFlow<String?> = _bufferingSoundId

    private val mediaAttributes = AudioAttributes.Builder()
        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .build()

    fun play(
        context: Context,
        soundId: String,
        urlOrPath: String,
        title: String = "Sound",
        isLocalUri: Boolean = false
    ) {
        if (_playingSoundId.value == soundId || _bufferingSoundId.value == soundId) {
            stop()
            return
        }

        val token = playToken.incrementAndGet()
        playJob?.cancel()
        releasePlayerOnly()

        val appContext = context.applicationContext
        appContextRef = appContext

        if (isLocalUri) {
            _bufferingSoundId.value = null
            _playingSoundId.value = soundId
            _playingSoundTitle.value = title
            startLocalUri(appContext, soundId, urlOrPath, title, token)
            return
        }

        playJob = scope.launch {
            val cachedFile = cachedFileFor(appContext, urlOrPath)
            if (cachedFile.exists() && cachedFile.length() > 0L) {
                cachedFile.setLastModified(System.currentTimeMillis())
                if (playToken.get() != token) return@launch
                _bufferingSoundId.value = null
                _playingSoundId.value = soundId
                _playingSoundTitle.value = title
                startLocalFile(appContext, cachedFile, title, token)
                return@launch
            }

            _bufferingSoundId.value = soundId
            _playingSoundId.value = null
            _playingSoundTitle.value = title

            val downloaded = withContext(Dispatchers.IO) {
                downloadToCache(urlOrPath, cachedFile)
            }

            if (playToken.get() != token) return@launch
            _bufferingSoundId.value = null

            if (downloaded != null && downloaded.exists() && downloaded.length() > 0L) {
                _playingSoundId.value = soundId
                _playingSoundTitle.value = title
                startLocalFile(appContext, downloaded, title, token)
            } else {
                _playingSoundId.value = soundId
                _playingSoundTitle.value = title
                startRemoteFallback(appContext, urlOrPath, title, token)
            }
        }
    }

    private fun startLocalFile(context: Context, file: File, title: String, token: Int) {
        try {
            requestAudioFocus(context)
            val player = createBasePlayer(context, token).apply {
                setDataSource(file.absolutePath)
                prepare()
                if (playToken.get() == token) {
                    start()
                    if (backgroundPlaybackEnabled) SoundPlaybackService.startOrUpdate(context, title)
                }
            }
            mediaPlayer = player
        } catch (_: Exception) {
            if (playToken.get() == token) stop()
        }
    }

    private fun startLocalUri(context: Context, soundId: String, uriStr: String, title: String, token: Int) {
        try {
            requestAudioFocus(context)
            val player = createBasePlayer(context, token).apply {
                setDataSource(context, Uri.parse(uriStr))
                setOnPreparedListener { mp ->
                    if (playToken.get() == token) {
                        runCatching {
                            mp.start()
                            if (backgroundPlaybackEnabled) SoundPlaybackService.startOrUpdate(context, title)
                        }.onFailure { stop() }
                    }
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            if (playToken.get() == token) stop()
        }
    }

    private fun startRemoteFallback(context: Context, url: String, title: String, token: Int) {
        try {
            requestAudioFocus(context)
            val player = createBasePlayer(context, token).apply {
                setDataSource(url)
                setOnPreparedListener { mp ->
                    if (playToken.get() == token) {
                        runCatching {
                            mp.start()
                            if (backgroundPlaybackEnabled) SoundPlaybackService.startOrUpdate(context, title)
                        }.onFailure { stop() }
                    }
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (_: Exception) {
            if (playToken.get() == token) stop()
        }
    }

    private fun createBasePlayer(context: Context, token: Int): MediaPlayer {
        return MediaPlayer().apply {
            setAudioAttributes(mediaAttributes)
            setOnErrorListener { _, _, _ ->
                if (playToken.get() == token) {
                    _playingSoundId.value = null
                    _playingSoundTitle.value = null
                    _bufferingSoundId.value = null
                    abandonAudioFocus()
                    SoundPlaybackService.stop(context)
                }
                true
            }
            setOnCompletionListener {
                if (playToken.get() == token) {
                    _playingSoundId.value = null
                    _playingSoundTitle.value = null
                    _bufferingSoundId.value = null
                    abandonAudioFocus()
                    SoundPlaybackService.stop(context)
                }
            }
        }
    }

    private fun requestAudioFocus(context: Context) {
        val am = audioManager ?: (context.getSystemService(Context.AUDIO_SERVICE) as AudioManager).also {
            audioManager = it
        }
        if (focusRequest == null) {
            focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                .setAudioAttributes(mediaAttributes)
                .build()
        }
        focusRequest?.let { am.requestAudioFocus(it) }
    }

    private fun abandonAudioFocus() {
        val am = audioManager ?: return
        focusRequest?.let { runCatching { am.abandonAudioFocusRequest(it) } }
    }

    private fun releasePlayerOnly() {
        runCatching {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                reset()
                release()
            }
        }
        mediaPlayer = null
        abandonAudioFocus()
    }

    fun stop(fromService: Boolean = false) {
        playToken.incrementAndGet()
        playJob?.cancel()
        playJob = null
        releasePlayerOnly()
        _playingSoundId.value = null
        _playingSoundTitle.value = null
        _bufferingSoundId.value = null
        if (!fromService) {
            appContextRef?.let { SoundPlaybackService.stop(it) }
        }
    }

    fun getOrDownloadCachedFile(context: Context, mp3Url: String): File? {
        val file = cachedFileFor(context.applicationContext, mp3Url)
        if (file.exists() && file.length() > 0L) {
            file.setLastModified(System.currentTimeMillis())
            return file
        }
        return downloadToCache(mp3Url, file)
    }

    private fun cachedFileFor(context: Context, url: String): File {
        val dir = File(context.cacheDir, "sound_cache").apply { mkdirs() }
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(url.toByteArray())
            .joinToString("") { "%02x".format(it) }
            .take(24)
        return File(dir, "$hash.mp3")
    }

    private fun downloadToCache(url: String, destFile: File): File? {
        return try {
            val request = Request.Builder()
                .url(url)
                .header("Referer", "https://www.myinstants.com/")
                .build()
            NetworkModule.okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body ?: return null
                val temp = File(destFile.parentFile, "${destFile.name}.tmp")
                body.byteStream().use { input ->
                    FileOutputStream(temp).use { output -> input.copyTo(output) }
                }
                if (temp.length() > 0L) {
                    if (destFile.exists()) destFile.delete()
                    temp.renameTo(destFile)
                    trimSoundCacheIfNeeded(destFile.parentFile)
                    destFile
                } else {
                    temp.delete()
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun trimSoundCacheIfNeeded(dir: File?) {
        if (dir == null || !dir.exists()) return
        val files = dir.listFiles()?.sortedBy { it.lastModified() } ?: return
        var total = files.sumOf { it.length() }
        for (file in files) {
            if (total <= MAX_SOUND_CACHE_BYTES) break
            val size = file.length()
            if (file.delete()) total -= size
        }
    }
}
