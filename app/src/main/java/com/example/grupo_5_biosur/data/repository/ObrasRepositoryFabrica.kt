package com.example.grupo_5_biosur.data.repository

import android.content.Context
import com.example.grupo_5_biosur.BuildConfig
import com.example.grupo_5_biosur.data.remote.RetrofitClient

/** Decide si la app usa solo el JSON local o también el backend REST. */
object ObrasRepositoryFabrica {

    fun crear(contexto: Context): ObrasRepository {
        val local = ObrasRepositoryArchivo(contexto)
        if (!BuildConfig.USAR_BACKEND) return local

        return ObrasRepositoryHibrido(local, RetrofitClient.obrasService).also {
            it.iniciarSincronizacion()
        }
    }
}
