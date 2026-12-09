package com.example.grupo_5_biosur

import com.example.grupo_5_biosur.data.model.CategoriaPersonal
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.data.model.UnidadMaterial
import com.example.grupo_5_biosur.data.model.conEquipamiento
import com.example.grupo_5_biosur.data.model.conMaterial
import com.example.grupo_5_biosur.data.model.conPersonal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecursosObraTest {

    @Test
    fun `agregar personal crea una fila nueva y limita la cantidad`() {
        val personal = emptyList<PersonalObra>().conPersonal(
            id = null,
            equipo = "Albañilería",
            categoria = CategoriaPersonal.MAESTRO,
            cantidad = 500
        )

        assertEquals(1, personal.size)
        assertTrue(personal.first().id > 0L)
        assertEquals(99, personal.first().cantidad)
        assertEquals(CategoriaPersonal.MAESTRO, personal.first().categoria)
    }

    @Test
    fun `editar personal reemplaza solo la fila indicada`() {
        val original = listOf(
            PersonalObra(10L, "Obra gruesa", CategoriaPersonal.CAPATAZ, 1),
            PersonalObra(11L, "Terminaciones", CategoriaPersonal.AYUDANTE, 2)
        )

        val actualizado = original.conPersonal(
            id = 11L,
            equipo = "Terminaciones",
            categoria = CategoriaPersonal.MAESTRO,
            cantidad = 3
        )

        assertEquals(original.first(), actualizado.first())
        assertEquals(11L, actualizado.last().id)
        assertEquals(CategoriaPersonal.MAESTRO, actualizado.last().categoria)
        assertEquals(3, actualizado.last().cantidad)
    }

    @Test
    fun `agregar equipamiento recorta el nombre y crea un id`() {
        val equipamiento = emptyList<EquipamientoObra>().conEquipamiento(
            id = null,
            nombre = "  Betonera  ",
            tipo = TipoEquipamiento.MAQUINARIA_LIVIANA,
            cantidad = 1
        )

        assertEquals("Betonera", equipamiento.first().nombre)
        assertTrue(equipamiento.first().id > 0L)
    }

    @Test
    fun `editar material conserva el id y limita cantidad y precio`() {
        val original = listOf(MaterialObra(20L, "Cemento", UnidadMaterial.SACO, 10.0, 9_500L))

        val actualizado = original.conMaterial(
            id = 20L,
            nombre = "  Cemento especial ",
            unidad = UnidadMaterial.KILO,
            cantidad = 2_000_000.0,
            precioUnitario = 2_000_000_000L
        )

        val fila = actualizado.single()
        assertEquals(20L, fila.id)
        assertEquals("Cemento especial", fila.nombre)
        assertEquals(UnidadMaterial.KILO, fila.unidad)
        assertEquals(999_999.0, fila.cantidad, 0.001)
        assertEquals(999_999_999L, fila.precioUnitario)
    }

    @Test
    fun `dos filas nuevas reciben ids distintos`() {
        val primera = emptyList<EquipamientoObra>().conEquipamiento(
            null, "Betonera", TipoEquipamiento.MAQUINARIA_LIVIANA, 1
        ).single()
        val segunda = emptyList<EquipamientoObra>().conEquipamiento(
            null, "Retroexcavadora", TipoEquipamiento.MAQUINARIA_PESADA, 1
        ).single()

        assertNotEquals(primera.id, segunda.id)
    }
}
