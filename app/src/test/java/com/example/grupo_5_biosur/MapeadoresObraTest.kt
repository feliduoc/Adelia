package com.example.grupo_5_biosur

import com.example.grupo_5_biosur.data.model.CategoriaPersonal
import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.Entry
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.model.Suceso
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.data.model.UnidadMaterial
import com.example.grupo_5_biosur.data.remote.aDto
import com.example.grupo_5_biosur.data.remote.aModelo
import com.example.grupo_5_biosur.data.remote.dto.ConfiguracionDto
import com.example.grupo_5_biosur.data.remote.dto.ObraDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

class MapeadoresObraTest {

    private val gson = Gson()

    private val obra = Obra(
        id = 1L,
        nombre = "Jornada de prueba",
        fecha = "2026-12-09",
        horaInicio = "08:00",
        horaFin = "17:00",
        ubicacion = "Santiago",
        latitud = -33.4489,
        longitud = -70.6693,
        personal = listOf(
            PersonalObra(2L, "Albañilería", CategoriaPersonal.MAESTRO, 1)
        ),
        equipamiento = listOf(
            EquipamientoObra(3L, "Betonera", TipoEquipamiento.MAQUINARIA_LIVIANA, 1)
        ),
        materiales = listOf(
            MaterialObra(4L, "Cemento", UnidadMaterial.SACO, 10.0, 9_500L)
        ),
        sucesos = listOf(
            Suceso(
                id = 5L,
                principal = Entry(6L, "10:00", "Nota", rutaFoto = "/foto.jpg"),
                adjuntos = listOf(Entry(7L, "10:05", rutaAudio = "/audio.3gp"))
            )
        )
    )

    @Test
    fun `una obra se convierte ida y vuelta sin perder datos`() {
        val dto = obra.aDto()

        val recuperada = dto.aModelo()

        assertEquals(obra, recuperada)
    }

    @Test
    fun `el DTO de obra sobrevive a la serializacion JSON`() {
        val json = gson.toJson(obra.aDto())

        val recuperada = gson.fromJson(json, ObraDto::class.java).aModelo()

        assertEquals(obra, recuperada)
    }

    @Test
    fun `la configuracion y sus enums sobreviven a JSON`() {
        val configuracion = ConfiguracionCostos(
            tarifasPersonal = mapOf(
                CategoriaPersonal.MAESTRO to 7_500L,
                CategoriaPersonal.AYUDANTE to 4_200L
            ),
            tarifasEquipamiento = mapOf(
                TipoEquipamiento.MAQUINARIA_PESADA to 23_000L
            ),
            herramientaMenorPorcentaje = 4,
            gastosGeneralesPorcentaje = 9,
            utilidadPorcentaje = 11,
            ivaPorcentaje = 19,
            mermaMaterialPorcentaje = 6
        )

        val json = gson.toJson(configuracion.aDto())
        val recuperada = gson.fromJson(json, ConfiguracionDto::class.java).aModelo()

        assertEquals(configuracion, recuperada)
    }
}
