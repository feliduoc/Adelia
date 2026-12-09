package com.example.grupo_5_biosur

import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.remote.dto.ObraDto
import com.example.grupo_5_biosur.data.remote.fusionarObras
import org.junit.Assert.assertEquals
import org.junit.Test

class FusionObrasTest {

    private fun obraLocal(id: Long, nombre: String) = Obra(
        id = id,
        nombre = nombre,
        fecha = "2026-12-09",
        horaInicio = "08:00",
        horaFin = "17:00"
    )

    private fun obraRemota(id: Long, nombre: String) = ObraDto(
        id = id,
        nombre = nombre,
        fecha = "2026-12-09",
        horaInicio = "08:00",
        horaFin = "17:00"
    )

    @Test
    fun `agrega las obras que solo existen en el servidor`() {
        val fusionadas = fusionarObras(
            locales = emptyList(),
            remotas = listOf(obraRemota(1L, "Remota"))
        )

        assertEquals(1, fusionadas.size)
        assertEquals("Remota", fusionadas.single().nombre)
    }

    @Test
    fun `la copia local gana cuando la obra existe en ambos lados`() {
        val fusionadas = fusionarObras(
            locales = listOf(obraLocal(1L, "Editada sin conexión")),
            remotas = listOf(obraRemota(1L, "Versión antigua"))
        )

        assertEquals(1, fusionadas.size)
        assertEquals("Editada sin conexión", fusionadas.single().nombre)
    }

    @Test
    fun `conserva las obras locales y agrega las remotas nuevas`() {
        val fusionadas = fusionarObras(
            locales = listOf(obraLocal(1L, "Local")),
            remotas = listOf(obraRemota(2L, "Remota"))
        )

        assertEquals(listOf(2L, 1L), fusionadas.map { it.id })
    }

    @Test
    fun `si el servidor responde vacío no borra las obras locales`() {
        val locales = listOf(obraLocal(1L, "Local"), obraLocal(2L, "Otra"))

        val fusionadas = fusionarObras(locales, remotas = emptyList())

        assertEquals(locales, fusionadas)
    }
}
