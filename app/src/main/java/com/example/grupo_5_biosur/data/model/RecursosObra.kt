package com.example.grupo_5_biosur.data.model

import com.example.grupo_5_biosur.util.GeneradorId

/**
 * Operaciones compartidas por el formulario de nueva obra y la gestión de una obra.
 * Si [id] es null se agrega una fila nueva; si existe, se reemplaza solo esa fila.
 */

fun List<PersonalObra>.conPersonal(
    id: Long?,
    equipo: String?,
    categoria: CategoriaPersonal,
    cantidad: Int
): List<PersonalObra> {
    val cantidadSegura = cantidad.coerceIn(1, 99)
    return if (id == null) {
        this + PersonalObra(GeneradorId.nuevo(), equipo, categoria, cantidadSegura)
    } else {
        map { fila ->
            if (fila.id == id) {
                fila.copy(equipo = equipo, categoria = categoria, cantidad = cantidadSegura)
            } else {
                fila
            }
        }
    }
}

fun List<EquipamientoObra>.conEquipamiento(
    id: Long?,
    nombre: String,
    tipo: TipoEquipamiento,
    cantidad: Int
): List<EquipamientoObra> {
    val nombreLimpio = nombre.trim()
    val cantidadSegura = cantidad.coerceIn(1, 99)
    return if (id == null) {
        this + EquipamientoObra(GeneradorId.nuevo(), nombreLimpio, tipo, cantidadSegura)
    } else {
        map { fila ->
            if (fila.id == id) {
                fila.copy(nombre = nombreLimpio, tipo = tipo, cantidad = cantidadSegura)
            } else {
                fila
            }
        }
    }
}

fun List<MaterialObra>.conMaterial(
    id: Long?,
    nombre: String,
    unidad: UnidadMaterial,
    cantidad: Double,
    precioUnitario: Long
): List<MaterialObra> {
    val nombreLimpio = nombre.trim()
    val cantidadSegura = cantidad.coerceAtMost(999_999.0)
    val precioSeguro = precioUnitario.coerceAtMost(999_999_999L)
    return if (id == null) {
        this + MaterialObra(GeneradorId.nuevo(), nombreLimpio, unidad, cantidadSegura, precioSeguro)
    } else {
        map { fila ->
            if (fila.id == id) {
                fila.copy(
                    nombre = nombreLimpio,
                    unidad = unidad,
                    cantidad = cantidadSegura,
                    precioUnitario = precioSeguro
                )
            } else {
                fila
            }
        }
    }
}
