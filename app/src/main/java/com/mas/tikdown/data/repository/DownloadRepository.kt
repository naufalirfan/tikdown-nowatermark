package com.mas.tikdown.data.repository

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.mas.tikdown.data.api.TikInfoResponse
import com.mas.tikdown.data.api.TikTokApiService
import com.mas.tikdown.data.db.AppDatabase
import com.mas.tikdown.data.db.DownloadEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class DownloadRepository(private val context: Context) {
    // ponytail: kosong = backend belum diisi; isi BuildConfig.TIKDOWN_BASE_URL saat ready
    private val baseUrl: String = "https://tikdown-api-beta.vercel.app/" // live; ganti jika pindah domain
    private val httpClient: OkHttpClient by lazy {
        val log = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(log)
            .build()
    }
    private val api: TikTokApiService? by lazy {
        if (baseUrl.isBlank()) null else {
            Retrofit.Builder().baseUrl(baseUrl).client(httpClient)
                .addConverterFactory(GsonConverterFactory.create()).build()
                .create(TikTokApiService::class.java)
        }
    }
    private val db by lazy {
        androidx.room.Room.databaseBuilder(context, AppDatabase::class.java, "tikdown.db").build()
    }
    fun historyFlow() = db.historyDao().observeAll()

    suspend fun fetchInfo(url: String): Result<TikInfoResponse> = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank()) return@withContext Result.failure(Exception("Backend belum diset — isi baseUrl di DownloadRepository"))
        
        // 1. Coba via Retrofit
        try {
            if (api != null) {
                val res = api!!.fetchInfo(url)
                if (res.isSuccessful && res.body() != null) {
                    return@withContext Result.success(res.body()!!)
                }
            }
        } catch (_: Throwable) {
            // Jika ada ClassCastException / reflection issue di Retrofit / R8, lanjut ke fallback OkHttp
        }

        // 2. Direct OkHttp fallback (kebal R8 / reflection issue)
        try {
            val encoded = java.net.URLEncoder.encode(url, "UTF-8")
            val targetUrl = "${baseUrl.trimEnd('/')}/api/info?url=$encoded"
            val req = okhttp3.Request.Builder()
                .url(targetUrl)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 TikDown/1.0.4")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                val json = resp.body?.string()
                if (resp.isSuccessful && !json.isNullOrBlank()) {
                    val parsed = com.google.gson.Gson().fromJson(json, TikInfoResponse::class.java)
                    if (parsed != null) {
                        return@withContext Result.success(parsed)
                    }
                }
                Result.failure(Exception("API respon ${resp.code}: gagal memproses link TikTok"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Download via streaming, simpan ke Movies/TikDown atau Music/TikDown
    suspend fun downloadToGallery(info: TikInfoResponse, asAudio: Boolean, preferHd: Boolean = false): Result<File> = withContext(Dispatchers.IO) {
        try {
            var src: String? = if (asAudio) (info.musicUrl ?: info.music)
                else (if (preferHd) (info.hdplay ?: info.play) else info.play) ?: info.videoUrl
            if (src.isNullOrBlank()) return@withContext Result.failure(Exception("URL ${if (asAudio) "audio" else "video"} kosong"))
            if (src.startsWith("/")) src = "https://www.tikwm.com$src"
            val ext = if (asAudio) "mp3" else "mp4"
            val mimeType = if (asAudio) "audio/mpeg" else "video/mp4"
            val name = "tikdown_${System.currentTimeMillis()}.$ext"
            val outFile = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val appDir = File(context.getExternalFilesDir(null), "TikDown").apply { mkdirs() }
                File(appDir, name)
            } else {
                val dir = if (asAudio) Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
                          else Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
                val outDir = File(dir, "TikDown").apply { mkdirs() }
                File(outDir, name)
            }

            val req = okhttp3.Request.Builder()
                .url(src)
                .header("User-Agent", "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful || resp.body == null) throw Exception("Gagal download: HTTP ${resp.code}")
                resp.body!!.byteStream().use { input ->
                    FileOutputStream(outFile).use { out -> input.copyTo(out) }
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val collection = if (asAudio) MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
                                 else MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                val relPath = (if (asAudio) Environment.DIRECTORY_MUSIC else Environment.DIRECTORY_MOVIES) + "/TikDown"
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                    put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                    put(MediaStore.MediaColumns.RELATIVE_PATH, relPath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val uri = context.contentResolver.insert(collection, values)
                    ?: throw Exception("Gagal membuat entry galeri (MediaStore)")
                try {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(outFile).use { input -> input.copyTo(out) }
                    } ?: throw Exception("Gagal menulis ke galeri")
                    values.clear()
                    values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    context.contentResolver.update(uri, values, null, null)
                } catch (e: Exception) {
                    context.contentResolver.delete(uri, null, null)
                    throw e
                }
            } else {
                android.media.MediaScannerConnection.scanFile(context, arrayOf(outFile.absolutePath), null, null)
            }

            val entity = DownloadEntity(
                tiktokUrl = src,
                title = info.title,
                thumbnail = info.resolvedThumbnail ?: info.thumbnail,
                filePath = outFile.absolutePath,
                type = if(asAudio) "audio" else "video"
            )
            db.historyDao().insert(entity)
            Result.success(outFile)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun delete(id: Long) = db.historyDao().delete(id)
}
