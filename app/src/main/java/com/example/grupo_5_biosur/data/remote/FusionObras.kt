package com.example.grupo_5_biosur.data.remote

import com.example.grupo_5_biosur.data.model.Obra
import com.example.grupo_5_biosur.data.remote.dto.ObraDto

/**
 * Une la copia local con la del servidor sin perder trabajo hecho sin conexión.
 * Para los IDs repetidos gana la versión local; las obras que solo están en el
 * servidor se agregan al final.
 */
internal fun fusionarObras(locales: List<Obra>, remotas: List<ObraDto>): List<Obra> {
    val localesPorId = locales.associateBy { it.id }
    val idsRemotos = remotas.mapTo(HashSet()) { it.id }

    return buildList(remotas.size + locales.size) {
        remotas.forEach { dto ->
            add(localesPorId[dto.id] ?: dto.aModelo())
        }
        locales.filter { it.id !in idsRemotos }.forEach(::add)
    }
}
