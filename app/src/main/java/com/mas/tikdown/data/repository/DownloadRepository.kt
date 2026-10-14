package com.mas.tikdown.data.repository

import android.content.Context
import android.os.Environment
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
import java.io.FileOutputStream
import java.net.URL

class DownloadRepository(private val context: Context) {
    // ponytail: kosong = backend belum diisi; isi BuildConfig.TIKDOWN_BASE_URL saat ready
    private val baseUrl: String = "https://tikdown-api-beta.vercel.app/" // live; ganti jika pindah domain
    private val api: TikTokApiService? by lazy {
        if (baseUrl.isBlank()) null else {
            val log = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
            val client = OkHttpClient.Builder().addInterceptor(log).build()
            Retrofit.Builder().baseUrl(baseUrl).client(client)
                .addConverterFactory(GsonConverterFactory.create()).build()
                .create(TikTokApiService::class.java)
        }
    }
    private val db by lazy {
        androidx.room.Room.databaseBuilder(context, AppDatabase::class.java, "tikdown.db").build()
    }
    fun historyFlow() = db.historyDao().observeAll()

    suspend fun fetchInfo(url: String): Result<TikInfoResponse> = withContext(Dispatchers.IO) {
        if (baseUrl.isBlank() || api == null) return@withContext Result.failure(Exception("Backend belum diset — isi baseUrl di DownloadRepository (BuildConfig)"))
        try {
            val res = api!!.fetchInfo(url)
            if (res.isSuccessful && res.body() != null) Result.success(res.body()!!)
            else Result.failure(Exception("API ${res.code()} ${res.message()} — cek BASE_URL / RapidAPI key"))
        } catch (e: Exception) { Result.failure(e) }
    }

    // Download via streaming, simpan ke Movies/TikDown atau Music/TikDown
    suspend fun downloadToGallery(info: TikInfoResponse, asAudio: Boolean, preferHd: Boolean = false): Result<File> = withContext(Dispatchers.IO) {
        try {
            var src: String? = if (asAudio) (info.musicUrl ?: info.music)
                else (if (preferHd) (info.hdplay ?: info.play) else info.play) ?: info.videoUrl
            if (src.isNullOrBlank()) return@withContext Result.failure(Exception("URL ${if (asAudio) "audio" else "video"} kosong"))
            if (src.startsWith("/")) src = "https://www.tikwm.com$src"
            val ext = if (asAudio) "mp3" else "mp4"
            val dir = if (asAudio) Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC)
                      else Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES)
            val outDir = File(dir, "TikDown").apply { mkdirs() }
            val name = "tikdown_${System.currentTimeMillis()}.$ext"
            val outFile = File(outDir, name)
            URL(src).openStream().use { input ->
                FileOutputStream(outFile).use { out -> input.copyTo(out) }
            }
            val entity = DownloadEntity(
                tiktokUrl = src, title = info.title, thumbnail = info.thumbnail,
                filePath = outFile.absolutePath, type = if(asAudio) "audio" else "video"
            )
            db.historyDao().insert(entity)
            // scan media
            android.media.MediaScannerConnection.scanFile(context, arrayOf(outFile.absolutePath), null, null)
            Result.success(outFile)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun delete(id: Long) = db.historyDao().delete(id)
}
