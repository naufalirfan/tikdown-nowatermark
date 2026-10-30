package com.mas.tikdown.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import java.io.File

/** Notifikasi "unduhan selesai" + tap untuk membuka file. */
object DownloadNotifier {
    private const val CHANNEL = "download_done"
    private const val ID = 1001

    fun success(ctx: Context, file: File, isAudio: Boolean) {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, "Unduhan selesai", NotificationManager.IMPORTANCE_DEFAULT)
        )

        val mime = if (isAudio) "audio/*" else "video/*"
        val open = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(FileProvider.getUriForFile(ctx, ctx.packageName + ".provider", file), mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val pi = PendingIntent.getActivity(
            ctx, file.absolutePath.hashCode(), open,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val n = NotificationCompat.Builder(ctx, CHANNEL)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(if (isAudio) "Audio berhasil diunduh" else "Video berhasil diunduh")
            .setContentText(file.name)
            .setStyle(NotificationCompat.BigTextStyle().bigText("${file.name}\n${file.parent}"))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()
        // Android 13+ tanpa izin POST_NOTIFICATIONS -> SecurityException, jangan crash
        try { nm.notify(ID, n) } catch (_: SecurityException) {}
    }
}
