package com.musicapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.musicapp.databinding.ActivityMainBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    lateinit var adapter: ArtistAdapter
    private val artistId = arrayOf(290619, 5622072, 7735124, 3830821, 12246, 384236, 246791, 312656, 4050205, 405736, 5017623, 6982223, 11649473, 288166, 8419888, 76708242, 1199677)
    private val artistList = MutableList<Artist?>(artistId.size) { null }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // for Notification
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if(ActivityCompat.checkSelfPermission (
                    this,
                    Manifest.permission.POST_NOTIFICATIONS)
                == PackageManager.PERMISSION_GRANTED
            ) {}
            else {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 200)
            }
        }

        adapter = ArtistAdapter(this@MainActivity, artistList)
        binding.recyclerView.adapter = adapter
        binding.recyclerView.layoutManager = LinearLayoutManager(this@MainActivity)

        adapter.setOnItemClickListener(object: ArtistAdapter.onClickListener {
            override fun onClicking(position: Int) {
                val i = Intent(this@MainActivity, Music::class.java)
                i.putExtra("artistName", artistList[position]?.name)
                startActivity(i)
            }
        })

        val retrofit = Retrofit.Builder()
            .baseUrl("https://deezerdevs-deezer.p.rapidapi.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiInterface::class.java)

        for(id in artistId) {
            val retrofitData = retrofit.getArtistById(id.toString())

            retrofitData.enqueue(object: Callback<Artist?> {
                override fun onResponse(
                    call: Call<Artist?>,
                    response: Response<Artist?>
                ) {
                    response.body()?.let {
                        val index = artistId.indexOf(it.id)
//                        artistList.add(it)    // this also works but everytime api runs the data gets shuffled like: artists changed their position everytime.
//                        artistList.add(index, it)

                        // artistList also works but I was getting IndexOutOfBoundsException initially as artistList is empty and I was trying to access artistList.add(index, it), so I used mutableList and replaced all null values in mutableList with Artist
                        artistList[index] = it
                        adapter.notifyItemChanged(index)

//                        adapter.notifyDataSetChanged()    // Both works same but below is more efficient
                        adapter.notifyItemInserted(artistList.size - 1)
                    }
                }
                override fun onFailure(
                    call: Call<Artist?>,
                    t: Throwable
                ) {
                    Log.d("Failure: ", t.message!!)
                }
            })
        }
    }
}