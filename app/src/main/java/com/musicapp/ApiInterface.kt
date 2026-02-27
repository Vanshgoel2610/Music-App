package com.musicapp

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiInterface {
    @Headers("x-rapidapi-key: b1d4178f14mshe9748588d4e6574p148f00jsnf26efb90de07",
        "x-rapidapi-host: deezerdevs-deezer.p.rapidapi.com")
    @GET("search")
    fun getData(@Query("q") artistName: String?): Call<MyData>


    @Headers("x-rapidapi-key: b1d4178f14mshe9748588d4e6574p148f00jsnf26efb90de07",
        "x-rapidapi-host: deezerdevs-deezer.p.rapidapi.com")
    @GET("artist/{id}")
    fun getArtistById(@Path("id") artistId: String): Call<Artist>
}