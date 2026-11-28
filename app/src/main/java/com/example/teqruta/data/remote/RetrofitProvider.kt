package com.example.teqruta.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitProvider {

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val backendClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(6, TimeUnit.SECONDS)
        .writeTimeout(6, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()

    private val externalClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(logging)
        .build()

    val mindicadorApi: MindicadorApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://mindicador.cl/")
            .client(externalClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MindicadorApiService::class.java)
    }

    val openMeteoApi: OpenMeteoApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(externalClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoApiService::class.java)
    }

    private fun normalizarHost(host: String): String {
        return host.trim()
            .removePrefix("http://")
            .removePrefix("https://")
            .substringBefore("/")
            .substringBefore(":")
            .ifBlank { "10.0.2.2" }
    }

    fun usuariosApi(host: String): UsuariosApiService {
        val cleanHost = normalizarHost(host)
        return Retrofit.Builder()
            .baseUrl("http://$cleanHost:8081/")
            .client(backendClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuariosApiService::class.java)
    }

    fun catalogoApi(host: String): CatalogoApiService {
        val cleanHost = normalizarHost(host)
        return Retrofit.Builder()
            .baseUrl("http://$cleanHost:8082/")
            .client(backendClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CatalogoApiService::class.java)
    }

    fun trasladosApi(host: String): TrasladosApiService {
        val cleanHost = normalizarHost(host)
        return Retrofit.Builder()
            .baseUrl("http://$cleanHost:8083/")
            .client(backendClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TrasladosApiService::class.java)
    }
}
