package com.example.randomizadorprendas.api

import com.example.randomizadorprendas.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object PrendasApiClient {

    // URL base de la API ASOS RapidAPI
    private const val BASE_URL = "https://asos2.p.rapidapi.com/"

    // Interceptor de logging (solo para depuración)
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Interceptor para agregar los headers de RapidAPI a cada solicitud
    private val apiKeyInterceptor = okhttp3.Interceptor { chain ->
        val request = chain.request().newBuilder()
            .addHeader("X-RapidAPI-Key", BuildConfig.RAPIDAPI_KEY)
            .addHeader("X-RapidAPI-Host", BuildConfig.RAPIDAPI_HOST)
            .build()
        chain.proceed(request)
    }

    // Cliente HTTP con los interceptores configurados
    private val client = OkHttpClient.Builder()
        .addInterceptor(apiKeyInterceptor)
        .addInterceptor(logging)
        .build()

    // Conversor JSON → Kotlin (Moshi)
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // Retrofit configurado con la URL base y el cliente
    val service: PrendasService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PrendasService::class.java)
    }
}
