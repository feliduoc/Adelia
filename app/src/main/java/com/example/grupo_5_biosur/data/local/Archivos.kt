package com.example.grupo_5_biosur.data.local

import android.content.Context
import java.io.File

fun carpetaFotos(contexto: Context): File =
    File(contexto.filesDir, "fotos").apply { mkdirs() }

fun carpetaAudios(contexto: Context): File =
    File(contexto.filesDir, "audios").apply { mkdirs() }
