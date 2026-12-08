package com.example.grupo_5_biosur.util

import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.InformeObra
import com.example.grupo_5_biosur.data.model.LineaEquipamientoInforme
import com.example.grupo_5_biosur.data.model.LineaMaterialInforme
import com.example.grupo_5_biosur.data.model.LineaPersonalInforme
import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.model.TipoEquipamiento
import kotlin.math.roundToLong

/** Calcula el valor estimado de una obra a partir de sus recursos y la duración. */
object CalculadoraInforme {

    fun calcular(obra: Obra, configuracion: ConfiguracionCostos): InformeObra {
        val inicio = horaAMinutos(obra.horaInicio)
        val fin = horaAMinutos(obra.horaFin)
        val minutos = if (inicio != null && fin != null) (fin - inicio).coerceAtLeast(0) else 0
        val horas = minutos / 60.0

        val personal = obra.personal.map { fila ->
            val tarifa = configuracion.tarifaPersonal(fila.categoria)
            LineaPersonalInforme(
                equipo = fila.equipo ?: "Sin equipo",
                categoria = fila.categoria,
                cantidad = fila.cantidad,
                horas = horas,
                tarifaHora = tarifa,
                subtotal = (fila.cantidad * horas * tarifa).roundToLong()
            )
        }
        val subtotalPersonal = personal.sumOf { it.subtotal }

        val herramientaMenor =
            (subtotalPersonal * configuracion.herramientaMenorPorcentaje / 100.0).roundToLong()

        val equipamiento = obra.equipamiento.map { fila ->
            val tarifa = configuracion.tarifaEquipamiento(fila.tipo)
            val subtotal = if (fila.tipo == TipoEquipamiento.HERRAMIENTA) {
                // La herramienta menor se cobra como porcentaje de la mano de obra.
                0L
            } else {
                (fila.cantidad * horas * tarifa).roundToLong()
            }
            LineaEquipamientoInforme(
                nombre = fila.nombre,
                tipo = fila.tipo,
                cantidad = fila.cantidad,
                horas = horas,
                tarifaHora = tarifa,
                subtotal = subtotal
            )
        }
        val subtotalEquipamiento = equipamiento.sumOf { it.subtotal }

        val factorMerma = 1.0 + configuracion.mermaMaterialPorcentaje / 100.0
        val materiales = obra.materiales.map { fila ->
            LineaMaterialInforme(
                nombre = fila.nombre,
                unidad = fila.unidad,
                cantidad = fila.cantidad,
                precioUnitario = fila.precioUnitario,
                subtotal = (fila.cantidad * fila.precioUnitario * factorMerma).roundToLong()
            )
        }
        val subtotalMateriales = materiales.sumOf { it.subtotal }

        val costoDirecto = subtotalPersonal + herramientaMenor + subtotalEquipamiento + subtotalMateriales
        val gastosGenerales =
            (costoDirecto * configuracion.gastosGeneralesPorcentaje / 100.0).roundToLong()
        val utilidad =
            ((costoDirecto + gastosGenerales) * configuracion.utilidadPorcentaje / 100.0)
                .roundToLong()
        val subtotalNeto = costoDirecto + gastosGenerales + utilidad
        val iva = (subtotalNeto * configuracion.ivaPorcentaje / 100.0).roundToLong()

        return InformeObra(
            duracionHoras = horas,
            personal = personal,
            equipamiento = equipamiento,
            materiales = materiales,
            subtotalPersonal = subtotalPersonal,
            herramientaMenor = herramientaMenor,
            subtotalEquipamiento = subtotalEquipamiento,
            subtotalMateriales = subtotalMateriales,
            costoDirecto = costoDirecto,
            gastosGenerales = gastosGenerales,
            utilidad = utilidad,
            subtotalNeto = subtotalNeto,
            iva = iva,
            total = subtotalNeto + iva
        )
    }
}
