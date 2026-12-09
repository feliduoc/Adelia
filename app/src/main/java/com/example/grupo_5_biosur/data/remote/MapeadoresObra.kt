package com.example.grupo_5_biosur.data.remote

import com.example.grupo_5_biosur.data.model.ConfiguracionCostos
import com.example.grupo_5_biosur.data.model.EquipamientoObra
import com.example.grupo_5_biosur.data.model.Entry
import com.example.grupo_5_biosur.data.model.MaterialObra
import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.model.PersonalObra
import com.example.grupo_5_biosur.data.model.Suceso
import com.example.grupo_5_biosur.data.model.tarifasEquipamientoPorDefecto
import com.example.grupo_5_biosur.data.model.tarifasPersonalPorDefecto
import com.example.grupo_5_biosur.data.remote.dto.ConfiguracionDto
import com.example.grupo_5_biosur.data.remote.dto.EntradaDto
import com.example.grupo_5_biosur.data.remote.dto.EquipamientoDto
import com.example.grupo_5_biosur.data.remote.dto.MaterialDto
import com.example.grupo_5_biosur.data.remote.dto.ObraDto
import com.example.grupo_5_biosur.data.remote.dto.PersonalDto
import com.example.grupo_5_biosur.data.remote.dto.SucesoDto

/** Conversión entre los modelos de dominio de la app y los DTO de la API. */

fun Obra.aDto(): ObraDto = ObraDto(
    id = id,
    nombre = nombre,
    fecha = fecha,
    horaInicio = horaInicio,
    horaFin = horaFin,
    ubicacion = ubicacion,
    latitud = latitud,
    longitud = longitud,
    personal = personal.map { it.aDto() },
    equipamiento = equipamiento.map { it.aDto() },
    materiales = materiales.map { it.aDto() },
    sucesos = sucesos.map { it.aDto() }
)

fun ObraDto.aModelo(): Obra = Obra(
    id = id,
    nombre = nombre,
    fecha = fecha,
    horaInicio = horaInicio,
    horaFin = horaFin,
    ubicacion = ubicacion,
    latitud = latitud,
    longitud = longitud,
    personal = personal.map { it.aModelo() },
    equipamiento = equipamiento.map { it.aModelo() },
    materiales = materiales.map { it.aModelo() },
    sucesos = sucesos.map { it.aModelo() }
)

private fun PersonalObra.aDto(): PersonalDto = PersonalDto(
    id = id,
    equipo = equipo,
    categoria = categoria,
    cantidad = cantidad
)

private fun PersonalDto.aModelo(): PersonalObra = PersonalObra(
    id = id,
    equipo = equipo,
    categoria = categoria,
    cantidad = cantidad
)

private fun EquipamientoObra.aDto(): EquipamientoDto = EquipamientoDto(
    id = id,
    nombre = nombre,
    tipo = tipo,
    cantidad = cantidad,
    observacion = observacion
)

private fun EquipamientoDto.aModelo(): EquipamientoObra = EquipamientoObra(
    id = id,
    nombre = nombre,
    tipo = tipo,
    cantidad = cantidad,
    observacion = observacion
)

private fun MaterialObra.aDto(): MaterialDto = MaterialDto(
    id = id,
    nombre = nombre,
    unidad = unidad,
    cantidad = cantidad,
    precioUnitario = precioUnitario
)

private fun MaterialDto.aModelo(): MaterialObra = MaterialObra(
    id = id,
    nombre = nombre,
    unidad = unidad,
    cantidad = cantidad,
    precioUnitario = precioUnitario
)

private fun Suceso.aDto(): SucesoDto = SucesoDto(
    id = id,
    principal = principal.aDto(),
    adjuntos = adjuntos.map { it.aDto() }
)

private fun SucesoDto.aModelo(): Suceso = Suceso(
    id = id,
    principal = principal.aModelo(),
    adjuntos = adjuntos.map { it.aModelo() }
)

private fun Entry.aDto(): EntradaDto = EntradaDto(
    id = id,
    hora = hora,
    texto = texto,
    rutaFoto = rutaFoto,
    rutaAudio = rutaAudio
)

private fun EntradaDto.aModelo(): Entry = Entry(
    id = id,
    hora = hora,
    texto = texto,
    rutaFoto = rutaFoto,
    rutaAudio = rutaAudio
)

fun ConfiguracionCostos.aDto(): ConfiguracionDto = ConfiguracionDto(
    tarifasPersonal = tarifasPersonal,
    tarifasEquipamiento = tarifasEquipamiento,
    herramientaMenorPorcentaje = herramientaMenorPorcentaje,
    gastosGeneralesPorcentaje = gastosGeneralesPorcentaje,
    utilidadPorcentaje = utilidadPorcentaje,
    ivaPorcentaje = ivaPorcentaje,
    mermaMaterialPorcentaje = mermaMaterialPorcentaje
)

fun ConfiguracionDto.aModelo(): ConfiguracionCostos = ConfiguracionCostos(
    tarifasPersonal = tarifasPersonal.ifEmpty { tarifasPersonalPorDefecto },
    tarifasEquipamiento = tarifasEquipamiento.ifEmpty { tarifasEquipamientoPorDefecto },
    herramientaMenorPorcentaje = herramientaMenorPorcentaje,
    gastosGeneralesPorcentaje = gastosGeneralesPorcentaje,
    utilidadPorcentaje = utilidadPorcentaje,
    ivaPorcentaje = ivaPorcentaje,
    mermaMaterialPorcentaje = mermaMaterialPorcentaje
)
