package com.mas.tikdown.service

import android.app.*
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.mas.tikdown.R

class DownloadService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null
    override fun onCreate() {
        super.onCreate()
        val ch = NotificationChannel("download", "Download", NotificationManager.IMPORTANCE_LOW)
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(ch)
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notif = NotificationCompat.Builder(this, "download")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("TikDown")
            .setContentText(intent?.getStringExtra("text") ?: "Mengunduhâ¦")
            .setProgress(0,0,true)
            .setOngoing(true)
            .build()
        // targetSdk >= 35 butuh FGS type di startForeground
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val type: Int = when {
                intent?.hasExtra("fgs_type") && intent.getIntExtra("fgs_type", 0) == android.app.PendingIntent.FLAG_IMMUTABLE -> android.app.Notification.FLAG_NO_CLEAR
                else -> android.app.Notification.FLAG_NO_CLEAR
            }
            startForeground(1, notif.setFlags(type))
        } else {
            startForeground(1, notif)
        }
        return START_NOT_STICKY
    }
    fun updateProgress(p: Int, total: Int) {
        val notif = NotificationCompat.Builder(this, "download")
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle("Mengunduhâ¦ $p%")
            .setProgress(100, p, false).setOngoing(true).build()
        (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).notify(1, notif)
        if (p >= 100) stopSelf()
    }
}
