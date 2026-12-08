package com.example.grupo_5_biosur

import com.example.grupo_5_biosur.data.model.CategoriaPersonal
import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import com.example.grupo_5_biosur.data.model.UnidadMaterial
import com.example.grupo_5_biosur.util.CalculadoraInforme
import org.junit.Assert.assertEquals
import org.junit.Test

class CalculadoraInformeTest {

    private val obra = Obra(
        id = 1L,
        nombre = "Jornada de prueba",
        fecha = "2026-12-08",
        horaInicio = "08:00",
        horaFin = "17:00",
        personal = listOf(
            PersonalObra(
                id = 1L,
                equipo = "Albañilería",
                categoria = CategoriaPersonal.MAESTRO,
                cantidad = 1
            ),
            PersonalObra(
                id = 2L,
                equipo = "Albañilería",
                categoria = CategoriaPersonal.AYUDANTE,
                cantidad = 2
            )
        ),
        equipamiento = listOf(
            EquipamientoObra(
                id = 3L,
                nombre = "Betonera",
                tipo = TipoEquipamiento.MAQUINARIA_LIVIANA,
                cantidad = 1
            ),
            EquipamientoObra(
                id = 4L,
                nombre = "Llanas y palas",
                tipo = TipoEquipamiento.HERRAMIENTA,
                cantidad = 1
            )
        ),
        materiales = listOf(
            MaterialObra(
                id = 5L,
                nombre = "Cemento",
                unidad = UnidadMaterial.SACO,
                cantidad = 10.0,
                precioUnitario = 9_500L
            )
        )
    )

    @Test
    fun calculaElInformeConLaFormulaDePresupuesto() {
        val informe = CalculadoraInforme.calcular(obra, ConfiguracionCostos())

        // 08:00 a 17:00 son 9 horas literales.
        assertEquals(9.0, informe.duracionHoras, 0.001)

        // 1 maestro × 9 h × $7.000 + 2 ayudantes × 9 h × $4.000.
        assertEquals(135_000L, informe.subtotalPersonal)

        // 3% de la mano de obra.
        assertEquals(4_050L, informe.herramientaMenor)

        // La herramienta se cobra por porcentaje, no por hora.
        assertEquals(27_000L, informe.subtotalEquipamiento)

        // 10 sacos × $9.500 con 5% de merma.
        assertEquals(99_750L, informe.subtotalMateriales)

        // Costo directo: 135.000 + 4.050 + 27.000 + 99.750.
        assertEquals(265_800L, informe.costoDirecto)
        assertEquals(21_264L, informe.gastosGenerales)
        assertEquals(28_706L, informe.utilidad)
        assertEquals(315_770L, informe.subtotalNeto)
        assertEquals(59_996L, informe.iva)
        assertEquals(375_766L, informe.total)
    }

    @Test
    fun sinDuracionElInformeQuedaEnCero() {
        val sinHoras = obra.copy(horaInicio = "09:00", horaFin = "09:00")

        val informe = CalculadoraInforme.calcular(sinHoras, ConfiguracionCostos())

        assertEquals(0.0, informe.duracionHoras, 0.001)
        assertEquals(0L, informe.subtotalPersonal)
        assertEquals(0L, informe.subtotalEquipamiento)
        assertEquals(99_750L, informe.subtotalMateriales)
        assertEquals(99_750L, informe.costoDirecto)
    }

    @Test
    fun respetaLasTarifasYPorcentajesConfigurados() {
        val configuracion = ConfiguracionCostos(
            tarifasPersonal = mapOf(CategoriaPersonal.MAESTRO to 10_000L),
            herramientaMenorPorcentaje = 0,
            gastosGeneralesPorcentaje = 0,
            utilidadPorcentaje = 0,
            ivaPorcentaje = 0,
            mermaMaterialPorcentaje = 0
        )

        val soloMaestro = obra.copy(
            personal = listOf(
                PersonalObra(
                    id = 9L,
                    equipo = "Albañilería",
                    categoria = CategoriaPersonal.MAESTRO,
                    cantidad = 1
                )
            ),
            equipamiento = emptyList(),
            materiales = emptyList()
        )

        val informe = CalculadoraInforme.calcular(soloMaestro, configuracion)

        assertEquals(90_000L, informe.subtotalPersonal)
        assertEquals(0L, informe.herramientaMenor)
        assertEquals(90_000L, informe.costoDirecto)
        assertEquals(90_000L, informe.total)
    }
}
