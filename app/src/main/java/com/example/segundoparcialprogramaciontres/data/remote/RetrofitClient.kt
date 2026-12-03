package com.example.segundoparcialprogramaciontres.data.remote

import com.example.segundoparcialprogramaciontres.BuildConfig
import com.example.segundoparcialprogramaciontres.data.remote.api.DummyJsonApi
import com.example.segundoparcialprogramaciontres.data.remote.api.FrankfurterApi
import com.example.segundoparcialprogramaciontres.data.remote.api.JsonPlaceholderApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private const val URL_DUMMY_JSON = "https://dummyjson.com/"
    private const val URL_FRANKFURTER = "https://api.frankfurter.dev/v2/"
    private const val URL_JSON_PLACEHOLDER = "https://jsonplaceholder.typicode.com/"

    private val okHttpClient: OkHttpClient by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val dummyJsonApi: DummyJsonApi by lazy {
        crear(URL_DUMMY_JSON).create(DummyJsonApi::class.java)
    }

    val frankfurterApi: FrankfurterApi by lazy {
        crear(URL_FRANKFURTER).create(FrankfurterApi::class.java)
    }

    val jsonPlaceholderApi: JsonPlaceholderApi by lazy {
        crear(URL_JSON_PLACEHOLDER).create(JsonPlaceholderApi::class.java)
    }

    private fun crear(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}
