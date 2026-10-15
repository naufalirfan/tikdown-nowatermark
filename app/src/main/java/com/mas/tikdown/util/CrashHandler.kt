package com.mas.tikdown.util

import android.content.Context
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter

// Tangkap semua uncaught exception → tulis stack trace ke file.
// Dipanggil di TikDownApp.onCreate SEBELUM crash terjadi, jadi crash startup pasti ke-capture.
// File: Android/data/com.mas.tikdown/files/crash.log (mudah dikirim via file manager)
object CrashHandler {
    fun install(ctx: Context) {
        val dir = ctx.getExternalFilesDir(null) ?: ctx.filesDir
        val prev = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { t, e ->
            try {
                val sw = StringWriter()
                e.printStackTrace(PrintWriter(sw))
                val msg = "=== CRASH ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(java.util.Date())} thread=${t.name} ===\n$sw\n"
                Log.e("TikDownCrash", msg)
                File(dir, "crash.log").appendText(msg)
            } catch (_: Throwable) {
                // jangan sampai crash handler sendiri bikin crash
            } finally {
                prev?.uncaughtException(t, e)
            }
        }
    }
}