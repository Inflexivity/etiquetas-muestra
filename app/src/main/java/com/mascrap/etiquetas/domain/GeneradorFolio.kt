package com.mascrap.etiquetas.domain

import java.util.Locale

/**
 * Folios automáticos con formato M-AAAA-00001.
 * El consecutivo se reinicia cada año.
 */
object GeneradorFolio {
    const val PREFIJO = "M-"
    private val patron = Regex("""^M-(\d{4})-(\d+)$""")

    fun siguiente(ultimoFolio: String?, anioActual: Int): String {
        val coincidencia = ultimoFolio?.let { patron.matchEntire(it) }
        val consecutivo = if (coincidencia != null && coincidencia.groupValues[1].toInt() == anioActual) {
            coincidencia.groupValues[2].toInt() + 1
        } else {
            1
        }
        return String.format(Locale.ROOT, "%s%d-%05d", PREFIJO, anioActual, consecutivo)
    }
}
