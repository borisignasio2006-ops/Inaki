package com.example.inaki.data.remote.ors

import com.example.inaki.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitOrsInstance {
    private val okHttpClient: OkHttpClient by lazy {
        val builder = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            builder.addInterceptor(logging)
        }
        builder.addInterceptor { chain ->
            val original = chain.request()
            val apiKey = BuildConfig.ORS_API_KEY
            val requestBuilder = original.newBuilder()
            if (apiKey.isNotBlank()) {
                requestBuilder.header("Authorization", apiKey)
            }
            chain.proceed(requestBuilder.build())
        }
        builder.build()
    }

    val api: OrsApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.openrouteservice.org/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OrsApi::class.java)
    }
}
