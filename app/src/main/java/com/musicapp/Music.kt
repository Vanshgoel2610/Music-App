//package com.musicapp
//
//import android.media.MediaPlayer
//import android.os.Bundle
//import android.os.Handler
//import android.os.Looper
//import android.view.View
//import android.widget.Toast
//import androidx.activity.enableEdgeToEdge
//import androidx.appcompat.app.AppCompatActivity
//import androidx.core.net.toUri
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.musicapp.databinding.ActivityMusicBinding
//import retrofit2.Call
//import retrofit2.Callback
//import retrofit2.Response
//import retrofit2.Retrofit
//import retrofit2.converter.gson.GsonConverterFactory
//import java.util.concurrent.ThreadLocalRandom.current
//
//class Music : AppCompatActivity() {
//    lateinit var binding: ActivityMusicBinding
//    lateinit var my_adapter: MyAdapter
//    lateinit var recyclerView: RecyclerView
//    lateinit var dataList: List<Data>
//    private var mediaPlayer: MediaPlayer? = null
//    private var currentPosition: Int = -1
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        enableEdgeToEdge()
//
//        binding = ActivityMusicBinding.inflate(layoutInflater)
//        setContentView(binding.root)
//        lateinit var current: Data
//
////        window.statusBarColor = ContextCompat.getColor(this, R.color.status_bar)
////        WindowCompat.setDecorFitsSystemWindows(window, false)    // When enableEdgeToEdge() is enabled, Android makes the status bar transparent by default, so use this line.
////        WindowCompat.getInsetsController(window, window.decorView)
////            .isAppearanceLightStatusBars = true   // true for dark icons
//
//        val retrofit = Retrofit.Builder()
//            .baseUrl("https://deezerdevs-deezer.p.rapidapi.com/")
//            .addConverterFactory(GsonConverterFactory.create())
//            .build()
//            .create(ApiInterface::class.java)
//
//        val retrofitData = retrofit.getData(intent.getStringExtra("artistName"))
//
//        retrofitData.enqueue(object: Callback<MyData?> {
//            override fun onResponse(
//                call: Call<MyData?>,
//                response: Response<MyData?>
//            ) {
//                println("Size Check: ${response.body()?.data?.size}")
//                dataList = response.body()?.data!!
//                my_adapter = MyAdapter(this@Music, dataList)
//                recyclerView = binding.recyclerView
//                recyclerView.adapter = my_adapter
//                recyclerView.layoutManager = LinearLayoutManager(this@Music)
//
//                my_adapter.setOnMusicClickListener(object: MyAdapter.onMusicClickListener {
//                    override fun onPlay(position: Int) {
//                        current = dataList[position]
//                        mediaPlayer?.release()
//                        mediaPlayer = MediaPlayer().apply {
//                            setDataSource(current.preview)
//                            prepare()
//                        }
//                        currentPosition = position
//                        mediaPlayer?.start()
////                binding.play.visibility = View.INVISIBLE
////                holder.pause.visibility = View.VISIBLE
//                    }
//                    override fun onPause(position: Int) {
//                        mediaPlayer?.pause()
//                    }
//                    override fun onStop(position: Int) {
//                        mediaPlayer?.apply {
//                            pause()
//                            seekTo(0)
//                        }
//                    }
//                    override fun onSeek(position: Int, progress: Int) {
//                        mediaPlayer?.seekTo(progress)
//                    }
//                })
//            }
//
//            override fun onFailure(
//                call: Call<MyData?>,
//                t: Throwable
//            ) {
//                Toast.makeText(this@Music, "Failure: ${t.message}", Toast.LENGTH_SHORT).show()
//            }
//        })
//
//        handler.post(updateRunnable)
//    }
//
//    private val handler = Handler(Looper.getMainLooper())
//
//    private val updateRunnable = object : Runnable {
//        override fun run() {
//            mediaPlayer?.let {
//                if (currentPosition != -1) {
//                    my_adapter.updateProgress(
//                        currentPosition,
//                        it.currentPosition
//                    )
//                }
//            }
//            handler.postDelayed(this, 1000)
//        }
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//        handler.removeCallbacks(updateRunnable)
//        mediaPlayer?.release()
//    }
//}


package com.musicapp

import android.media.MediaPlayer
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.musicapp.databinding.ActivityMusicBinding
import retrofit2.*
import retrofit2.converter.gson.GsonConverterFactory

class Music : AppCompatActivity() {

    private lateinit var binding: ActivityMusicBinding
    private lateinit var myAdapter: MyAdapter
    private lateinit var dataList: List<Data>

    private var mediaPlayer: MediaPlayer? = null
    private var currentPosition: Int = -1

    private val handler = Handler(Looper.getMainLooper())

    private val updateRunnable = object : Runnable {
        override fun run() {
            mediaPlayer?.let {
                if (currentPosition != -1 && it.isPlaying) {
                    myAdapter.updateProgress(currentPosition, it.currentPosition)
                }
            }
            handler.postDelayed(this, 1000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMusicBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val retrofit = Retrofit.Builder()
            .baseUrl("https://deezerdevs-deezer.p.rapidapi.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiInterface::class.java)

        retrofit.getData(intent.getStringExtra("artistName"))
            .enqueue(object : Callback<MyData?> {

                override fun onResponse(
                    call: Call<MyData?>,
                    response: Response<MyData?>
                ) {
                    dataList = response.body()?.data ?: emptyList()

                    myAdapter = MyAdapter(this@Music, dataList)
                    binding.recyclerView.layoutManager =
                        LinearLayoutManager(this@Music)
                    binding.recyclerView.adapter = myAdapter

                    setupController()
                }

                override fun onFailure(call: Call<MyData?>, t: Throwable) {
                    Toast.makeText(
                        this@Music,
                        "Failure: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })

        handler.post(updateRunnable)
    }

    private fun setupController() {

        myAdapter.setOnMusicClickListener(object :
            MyAdapter.onMusicClickListener {

            override fun onPlay(position: Int) {

                val current = dataList[position]

                mediaPlayer?.release()

                mediaPlayer = MediaPlayer().apply {
                    setDataSource(current.preview)
                    prepareAsync()
                    setOnPreparedListener {
                        start()
                    }
                }

                currentPosition = position
            }

            override fun onPause(position: Int) {
                mediaPlayer?.pause()
            }

            override fun onStop(position: Int) {
                mediaPlayer?.apply {
                    pause()
                    seekTo(0)
                }
                myAdapter.updateProgress(position, 0)
            }

            override fun onSeek(position: Int, progress: Int) {
                mediaPlayer?.seekTo(progress)
            }
        })
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(updateRunnable)
        mediaPlayer?.release()
    }
}