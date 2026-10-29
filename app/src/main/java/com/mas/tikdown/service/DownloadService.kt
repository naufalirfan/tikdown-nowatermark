package com.mas.tikdown.service

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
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
        // targetSdk >= 34 wajib deklarasi FGS type di startForeground
        ServiceCompat.startForeground(
            this,
            1,
            notif,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            } else {
                0
            }
        )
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
