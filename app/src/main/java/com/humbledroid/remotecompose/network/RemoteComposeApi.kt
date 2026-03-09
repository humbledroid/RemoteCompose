package com.humbledroid.remotecompose.network

import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.http.GET

interface RemoteComposeApi {
    @GET("remote-compose")
    suspend fun getDocument(): ResponseBody
}

// TODO: change this to what your server run at
object RetrofitClient {
    val api: RemoteComposeApi = Retrofit.Builder()
        .baseUrl("http://192.168.29.65:8080/")
        .build()
        .create(RemoteComposeApi::class.java)
}
