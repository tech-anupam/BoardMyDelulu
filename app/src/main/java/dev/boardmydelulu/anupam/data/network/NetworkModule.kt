package dev.boardmydelulu.anupam.data.network

import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Cache
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import java.io.File
import java.util.concurrent.TimeUnit

object NetworkModule {

    private const val PRIMARY_URL = "https://boardmydelulu-api.vercel.app/"

    val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        isLenient = true
    }

    @Volatile
    private var appCache: Cache? = null

    fun init(context: Context) {
        if (appCache == null) {
            synchronized(this) {
                if (appCache == null) {
                    val cacheDir = File(context.applicationContext.cacheDir, "http_cache")
                    appCache = Cache(cacheDir, 25L * 1024L * 1024L)
                }
            }
        }
    }

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .apply { appCache?.let { cache(it) } }
            .connectionPool(ConnectionPool(5, 5, TimeUnit.MINUTES))
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .callTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    val primaryApi: BoardMyDeluluApi by lazy {
        Retrofit.Builder()
            .baseUrl(PRIMARY_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(BoardMyDeluluApi::class.java)
    }
}
