package com.example.appdueno.data.api

import android.content.Context
import com.example.appdueno.data.preferences.AdministradorPrefe
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Asegúrate de que termine en '/'
    private const val BASE_URL = "https://apimascotas.jmacboy.com/api/"

    fun initialize(context: Context) {
        AdministradorPrefe.initialize(context)
    }

    private val authInterceptor = Interceptor { chain ->
        // Usar la API síncrona del PreferencesManager (evita coroutines aquí)
        val token = AdministradorPrefe.getAuthToken()

        val requestBuilder = chain.request().newBuilder()
        if (!token.isNullOrEmpty()) {
            requestBuilder.addHeader("Authorization", "Bearer $token")
        }
        requestBuilder.addHeader("Accept", "application/json")

        chain.proceed(requestBuilder.build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    // Exponer el cliente para que otras capas (por ejemplo Coil) puedan reutilizarlo
    fun getOkHttpClient(): OkHttpClient = okHttpClient

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val apiService: ApiService by lazy { retrofit.create(ApiService::class.java) }
}
