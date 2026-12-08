package com.example.grupo_5_biosur.util

/** Genera ids numéricos únicos incluso si se crean varios en el mismo milisegundo. */
object GeneradorId {

    private var ultimo = 0L

    @Synchronized
    fun nuevo(): Long {
        val ahora = System.currentTimeMillis()
        ultimo = if (ahora > ultimo) ahora else ultimo + 1
        return ultimo
    }

    /** Evita repetir ids que ya existían al cargar datos persistidos. */
    @Synchronized
    fun sincronizar(maximo: Long) {
        if (maximo > ultimo) ultimo = maximo
    }
}
