package com.mascrap.etiquetas.domain

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Convierte el historial a CSV (RFC 4180) para cargarlo en el sistema de análisis o abrirlo en Excel.
 * La fecha va como AAAA-MM-DD HH:MM para que SQL Server y Excel la reconozcan sin ambigüedad.
 */
object ExportadorCsv {
    val ENCABEZADOS = listOf("folio", "tipo_muestra", "origen", "analista", "fecha", "copias")
    private val formatoFecha = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

    fun aCsv(etiquetas: List<Etiqueta>, zona: ZoneId = ZoneId.systemDefault()): String = buildString {
        appendLine(ENCABEZADOS.joinToString(","))
        // Del más antiguo al más reciente, que es el orden natural para importar.
        etiquetas.sortedBy { it.fechaMillis }.forEach { e ->
            val fecha = Instant.ofEpochMilli(e.fechaMillis).atZone(zona).format(formatoFecha)
            appendLine(listOf(e.folio, e.tipoMuestra, e.origen, e.analista, fecha, e.copias.toString()).joinToString(",") { escapar(it) })
        }
    }

    /** Pone entre comillas los valores con coma, comillas o saltos de línea, y duplica las comillas internas. */
    fun escapar(valor: String): String =
        if (valor.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + valor.replace("\"", "\"\"") + "\""
        } else {
            valor
        }
}
