package com.mascrap.etiquetas

import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.ExportadorCsv
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class ExportadorCsvTest {

    private val zona = ZoneId.of("America/Mexico_City")
    private fun millis(dia: Int, hora: Int) = LocalDateTime.of(2026, 12, dia, hora, 5).atZone(zona).toInstant().toEpochMilli()

    @Test
    fun `genera encabezados y filas ordenadas por fecha`() {
        val csv = ExportadorCsv.aCsv(
            listOf(
                Etiqueta(folio = "M-2026-00002", tipoMuestra = "Suelo", origen = "", analista = "Ana", fechaMillis = millis(18, 10)),
                Etiqueta(folio = "M-2026-00001", tipoMuestra = "Agua", origen = "Pozo 3", analista = "Ana", fechaMillis = millis(17, 9), copias = 2),
            ),
            zona,
        )
        val lineas = csv.trim().lines()
        assertEquals("folio,tipo_muestra,origen,analista,fecha,copias", lineas[0])
        assertEquals("M-2026-00001,Agua,Pozo 3,Ana,2026-12-17 09:05,2", lineas[1])
        assertEquals("M-2026-00002,Suelo,,Ana,2026-12-18 10:05,1", lineas[2])
    }

    @Test
    fun `escapa comas y comillas`() {
        assertEquals("\"Planta norte, línea 2\"", ExportadorCsv.escapar("Planta norte, línea 2"))
        assertEquals("\"Muestra \"\"A\"\"\"", ExportadorCsv.escapar("Muestra \"A\""))
        assertEquals("simple", ExportadorCsv.escapar("simple"))
    }
}
