package com.musicapp

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.Handler
import android.os.IBinder
import android.view.View
import android.widget.SeekBar
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.musicapp.databinding.ActivityPlayMusicBinding
import com.squareup.picasso.Picasso

class PlayMusic : AppCompatActivity() {

    lateinit var binding: ActivityPlayMusicBinding

    private var musicService: ForegroundService? = null
    private var isBound = false
    private val connection = object: ServiceConnection {
        override fun onServiceConnected(
            p0: ComponentName?,
            p1: IBinder?
        ) {
            // p1 is service
            val binder = p1 as ForegroundService.MusicBinder
            musicService = binder.getService()
            isBound = true
            updatePlayPauseUI()
        }

        override fun onServiceDisconnected(p0: ComponentName?) {
            isBound = false
        }
    }

    private fun updatePlayPauseUI() {
        if (musicService?.isPlaying() == true) {
            binding.play.visibility = View.INVISIBLE
            binding.pause.visibility = View.VISIBLE
        } else {
            binding.pause.visibility = View.INVISIBLE
            binding.play.visibility = View.VISIBLE
        }
    }
    override fun onResume() {
        super.onResume()
        if (isBound) updatePlayPauseUI()
    }

    override fun onStart() {
        super.onStart()
        val intent = Intent(this, ForegroundService::class.java)
        bindService(intent, connection, BIND_AUTO_CREATE)
    }
    override fun onStop() {
        super.onStop()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPlayMusicBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // intent
        val songImg = intent.getStringExtra("image")
        val artistSong = intent.getStringExtra("name")
        val artistName = intent.getStringExtra("artist")
        val song = intent.getStringExtra("song")

        // initializing properties
        val img = binding.img
        val name = binding.songName
        val artist = binding.artist
        val seekbar = binding.seekbar
        val beginTime = binding.start
        val endTime = binding.end
        val forward = binding.forward
        val play = binding.play
        val pause = binding.pause
        val rewind = binding.rewind

        Picasso.get()
            .load(songImg?.toUri())
            .placeholder(R.drawable.jahnavi_harrison)  // while loading
            .error(R.drawable.jahnavi_harrison)        // if failed
            .into(img)
        name.text = artistSong
        artist.text = artistName

        try {
            val i = Intent(this, ForegroundService::class.java)
            i.putExtra("img", songImg.toString())
            i.putExtra("songName", artistSong)
            i.putExtra("songArtist", artistName)
            i.putExtra("song", song)
            ContextCompat.startForegroundService(this, i)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        play.setOnClickListener {
            musicService?.play()
            play.visibility = View.INVISIBLE
            pause.visibility = View.VISIBLE
        }
        pause.setOnClickListener {
            musicService?.pause()
            pause.visibility = View.INVISIBLE
            play.visibility = View.VISIBLE
        }

        seekbar.setOnSeekBarChangeListener(object: SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(
                p0: SeekBar?,
                p1: Int,
                p2: Boolean
            ) {
                if(p2 && isBound) musicService?.seekTo(p1)
            }
            override fun onStartTrackingTouch(p0: SeekBar?) {}
            override fun onStopTrackingTouch(p0: SeekBar?) {}
        })

        val handler = Handler()
        handler.postDelayed(object: Runnable {
            override fun run() {
                if (isBound && musicService?.isPlayerReady() == true) {
                    updatePlayPauseUI()     // this will change the activity play/pause button when notification play/pause is clicked bez It runs every second.
                    val duration = musicService?.getDuration() ?: 0
                    val durSec = duration / 1000
                    val durMin = durSec / 60
                    val durSecond = durSec % 60
                    endTime.text = String.format("%02d:%02d", durMin, durSecond)

                    val current = musicService?.getCurrentPosition() ?: 0

                    seekbar.max = duration
                    seekbar.progress = current

                    val currSec = current / 1000
                    val currMin = currSec / 60
                    val currSecond = currSec % 60
                    beginTime.text = String.format("%02d:%02d", currMin, currSecond)
                }
                handler.postDelayed(this, 1000)
            }
        }, 0)

        forward.setOnClickListener {
            if (isBound) musicService?.forward()
        }

        rewind.setOnClickListener {
            if (isBound) musicService?.rewind()
        }
    }
}