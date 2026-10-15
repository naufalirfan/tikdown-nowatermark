package com.mas.tikdown.util

import android.annotation.SuppressLint
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

// Tangkap semua uncaught exception → tulis stack trace ke file.
// Dipanggil di TikDownApp.onCreate SEBELUM crash terjadi, jadi crash startup pasti ke-capture.
// Target utama: Downloads/crash-tikdown.log (publik, mudah dikirim).
// Fallback: Android/data/com.mas.tikdown/files/crash.log
object CrashHandler {
    @SuppressLint("ExternalStorage") // kotak lama: fallback Environment.getExternalStorageDirectory
    fun install(ctx: Context) {
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try {
                val sw = StringWriter()
                e.printStackTrace(PrintWriter(sw))
                val msg = "=== CRASH ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(java.util.Date())} thread=${t.name} ===\n$sw\n"
                Log.e("TikDownCrash", msg)
                writePublic(ctx, msg)
                val dir = ctx.getExternalFilesDir(null) ?: ctx.filesDir
                File(dir, "crash.log").appendText(msg)
            } catch (_: Throwable) {
                // jangan sampai crash handler sendiri bikin crash
            } finally {
                prev?.uncaughtException(t, e)
            }
        }
    }

    // Tulis ke Downloads (terlihat di File Manager / Galeri Files)
    private fun writePublic(ctx: Context, msg: String) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                val v = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "crash-tikdown.log")
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v) ?: return
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(msg.toByteArray()) }
            } else {
                @Suppress("DEPRECATION")
                val f = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "crash-tikdown.log")
                f.appendText(msg)
            }
        } catch (_: Throwable) {
        }
    }
}
