package com.musicapp

import android.content.Intent
import android.os.Bundle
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
    private lateinit var artistName: String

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

        artistName = intent.getStringExtra("artistName").toString()

        retrofit.getData(artistName)
            .enqueue(object : Callback<MyData?> {
                override fun onResponse(
                    call: Call<MyData?>,
                    response: Response<MyData?>
                ) {
                    dataList = response.body()?.data !!

                    myAdapter = MyAdapter(this@Music, dataList)
                    binding.recyclerView.layoutManager =
                        LinearLayoutManager(this@Music)
                    binding.recyclerView.adapter = myAdapter

                    myAdapter.setOnMusicClickListener(object: MyAdapter.onMusicClickListener {
                        override fun openMusic(position: Int) {
                            val curr = dataList[position]
                            val i = Intent(this@Music, PlayMusic::class.java)
                            i.putExtra("image", curr.album.cover)
                            i.putExtra("name", curr.title)
                            i.putExtra("artist", artistName)
                            i.putExtra("song", curr.preview)
                            startActivity(i)
                        }
                    })
                }

                override fun onFailure(call: Call<MyData?>, t: Throwable) {
                    Toast.makeText(
                        this@Music,
                        "Failure: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })

    }

    override fun onDestroy() {
        super.onDestroy()
    }
}