package com.example.grupo_5_biosur

import com.example.grupo_5_biosur.util.descripcionClima
import org.junit.Assert.assertEquals
import org.junit.Test

class ClimaUtilTest {

    @Test
    fun `traduce los codigos conocidos de la API`() {
        assertEquals("Despejado", descripcionClima(0))
        assertEquals("Parcialmente nublado", descripcionClima(2))
        assertEquals("Niebla", descripcionClima(45))
        assertEquals("Lluvia", descripcionClima(63))
        assertEquals("Nieve", descripcionClima(75))
        assertEquals("Tormenta con granizo", descripcionClima(96))
    }

    @Test
    fun `usa un texto generico para codigos desconocidos`() {
        assertEquals("Clima desconocido", descripcionClima(1234))
    }
}
