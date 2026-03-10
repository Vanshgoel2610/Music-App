package com.musicapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.media.MediaPlayer
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import com.squareup.picasso.Picasso
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.jvm.java

class ForegroundService: Service() {

    var mediaPlayer: MediaPlayer? = null
    private val ID = "IDd"
    private val VALUE = "value"
    private var currentImage: String? = null
    private var currentName: String? = null
    private var currentArtist: String? = null
    private var currentSong: String? = null
    private var isPrepared = false
    private var currentSongPlaying: String? = ""

    inner class MusicBinder : Binder() {
        fun getService(): ForegroundService = this@ForegroundService
    }
    private val binder = MusicBinder()
    override fun onBind(intent: Intent?): IBinder = binder

    fun play() {
        if (isPrepared && mediaPlayer?.isPlaying == false) {
            mediaPlayer?.start()
            showNotification()  // this will change the notification bar when activity play button is clicked
        }
    }
    fun pause() {
        if (isPrepared && mediaPlayer?.isPlaying == true) {
            mediaPlayer?.pause()
            showNotification()  // this will change the notification bar when activity pause button is clicked
        }
    }
    fun getDuration(): Int {
        return if (isPrepared) mediaPlayer?.duration ?: 0 else 0
    }
    fun getCurrentPosition(): Int {
        return if (isPrepared) mediaPlayer?.currentPosition ?: 0 else 0
    }
    fun seekTo(position: Int) = mediaPlayer?.seekTo(position)
    fun forward() = mediaPlayer?.seekTo(getCurrentPosition()+10000)
    fun rewind() = mediaPlayer?.seekTo(Math.max(getCurrentPosition()-10000, 0))
    fun isPlaying(): Boolean = mediaPlayer?.isPlaying == true
    fun isPlayerReady(): Boolean {
        return mediaPlayer != null && isPrepared
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "ACTION_PLAY_PAUSE" -> {
                if (isPlaying()) pause() else play()
                return START_STICKY
            }
            "ACTION_FORWARD" -> {
                forward()
                return START_STICKY
            }
            "ACTION_REWIND" -> {
                rewind()
                return START_STICKY
            }
        }

        // FIRST TIME SONG LOAD
        currentImage = intent?.getStringExtra("img")
        currentName = intent?.getStringExtra("songName")
        currentArtist = intent?.getStringExtra("songArtist")
        currentSong = intent?.getStringExtra("song")

        if (currentSongPlaying != null) {
            if (mediaPlayer == null) mediaPlayer = MediaPlayer()
            if (currentSongPlaying == currentSong) {

                if (!isPlaying()) {
                    play()
                }

                return START_STICKY
            }
            mediaPlayer?.reset()
            isPrepared = false
            currentSongPlaying = currentSong
            mediaPlayer?.apply {
                setDataSource(currentSong)
                prepareAsync()
                setOnPreparedListener {
                    isPrepared = true
                    start()
                    showNotification()
                }
            }
        }

        return START_STICKY
    }

    private fun showNotification() {
        notificationChannel()

        val remoteViews = RemoteViews(packageName, R.layout.activity_foreground_service)

//        Drawable resource -> setImageViewResource()
//        URL image	Load bitmap → setImageViewBitmap()
        var bitmap: Bitmap? = null
        CoroutineScope(Dispatchers.IO).launch {
            bitmap = Picasso.get().load(currentImage).get()
            withContext(Dispatchers.Main) {
                remoteViews.setImageViewBitmap(R.id.notif_img, bitmap)
                remoteViews.setTextViewText(R.id.notif_song, currentName ?: "Unknown")
                remoteViews.setTextViewText(R.id.notif_artist, currentArtist ?: "Unknown")

                // Change play/pause icon dynamically
                if (isPlaying()) {
                    remoteViews.setImageViewResource(
                        R.id.notif_play_pause,
                        R.drawable.outline_auto_read_pause_24
                    )
                } else {
                    remoteViews.setImageViewResource(
                        R.id.notif_play_pause,
                        R.drawable.baseline_play_circle_filled_24
                    )
                }

                // ACTION INTENTS
                val playIntent = Intent(this@ForegroundService, ForegroundService::class.java).apply {
                    action = "ACTION_PLAY_PAUSE"
                }
                val rewindIntent = Intent(this@ForegroundService, ForegroundService::class.java).apply {
                    action = "ACTION_REWIND"
                }
                val forwardIntent = Intent(this@ForegroundService, ForegroundService::class.java).apply {
                    action = "ACTION_FORWARD"
                }

//                Connecting Buttons to Intents
                remoteViews.setOnClickPendingIntent(
                    R.id.notif_play_pause,
                    PendingIntent.getService(this@ForegroundService, 1, playIntent, PendingIntent.FLAG_IMMUTABLE)
                )

                remoteViews.setOnClickPendingIntent(
                    R.id.notif_rewind,
                    PendingIntent.getService(this@ForegroundService, 2, rewindIntent, PendingIntent.FLAG_IMMUTABLE)
                )
                remoteViews.setOnClickPendingIntent(
                    R.id.notif_forward,
                    PendingIntent.getService(this@ForegroundService, 3, forwardIntent, PendingIntent.FLAG_IMMUTABLE)
                )

                // When song is playing I press Home button then press on Notification bar I was return to music
                // but img is not shown when back button is pressed then image is show, to resolve it all data is passed using putExtra
                val activityIntent = Intent(this@ForegroundService, PlayMusic::class.java).also {
                    it.putExtra("img", currentImage)
                    it.putExtra("songName", currentName)
                    it.putExtra("songArtist", currentArtist)
                    it.putExtra("song", currentSong)
                }
                activityIntent.flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
                val activityPending = PendingIntent.getActivity(
                    this@ForegroundService, 0, activityIntent, PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(this@ForegroundService, ID)
                    .setSmallIcon(R.drawable.ic_launcher_background)
                    .setCustomContentView(remoteViews)
                    .setCustomBigContentView(remoteViews)
                    .setContentIntent(activityPending)
                    .setOngoing(true)
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setStyle(NotificationCompat.DecoratedCustomViewStyle())
                    .build()

                startForeground(1, notification)
            }
        }
    }
    private fun notificationChannel() {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(ID, VALUE, NotificationManager.IMPORTANCE_DEFAULT)
            val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(notificationChannel)
        }
    }

    override fun onCreate() {
        super.onCreate()
    }
    override fun onDestroy() {
        super.onDestroy()
    }
}