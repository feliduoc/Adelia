package com.example.grupo_5_biosur.data.remote

import com.example.grupo_5_biosur.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Construye Retrofit una sola vez y expone los servicios REST de la app.
 * Cada API tiene su propia URL base y comparte el mismo cliente HTTP.
 */
object RetrofitClient {

    private const val URL_POSTS = "https://jsonplaceholder.typicode.com/"
    private const val URL_CLIMA = "https://api.open-meteo.com/"

    private val interceptorRegistro = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val clienteHttp = OkHttpClient.Builder()
        .addInterceptor(interceptorRegistro)
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    private fun retrofit(baseUrl: String): Retrofit = Retrofit.Builder()
        .baseUrl(if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/")
        .client(clienteHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val postService: PostService =
        retrofit(URL_POSTS).create(PostService::class.java)

    val climaService: ClimaService =
        retrofit(URL_CLIMA).create(ClimaService::class.java)

    val obrasService: ObrasService by lazy {
        retrofit(BuildConfig.API_BASE_URL).create(ObrasService::class.java)
    }
}
