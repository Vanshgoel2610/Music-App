package com.musicapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log.i
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.squareup.picasso.Picasso

class ForegroundService: Service() {
    override fun onBind(p0: Intent?): IBinder? {
        return null
    }
    override fun onCreate() {
        super.onCreate()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        notificationChannel()

        val i = Intent(this, Music::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE)
        val title = intent?.getStringExtra("title")
        val coverImg = intent?.getStringExtra("cover")
        val bitmap = Picasso.get().load(coverImg).get()
        val notification = NotificationCompat.Builder(this, "Id")
            .setSmallIcon(R.drawable.chaitanya)
            .setLargeIcon(bitmap)
            .setContentTitle(title)
            .setContentText("Krishna")
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        val notificationManager = NotificationManagerCompat.from(this)
        startForeground(1, notification)

        return super.onStartCommand(intent, flags, startId)
    }
    private fun notificationChannel() {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel("Id", "Value", NotificationManager.IMPORTANCE_HIGH)
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(notificationChannel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}