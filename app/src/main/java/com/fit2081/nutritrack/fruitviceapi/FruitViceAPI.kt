package com.fit2081.nutritrack.fruitviceapi

import java.util.concurrent.TimeUnit
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient

/**
 * Singleton object for accessing the FruitVice API
 *
 * **/
object FruitApiClient {
    private const val BASE_URL = "https://www.fruityvice.com/"


    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofitBuilder = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())

    val fruitVice: FruitVice by lazy {
        retrofitBuilder.build().create(FruitVice::class.java)
    }
}