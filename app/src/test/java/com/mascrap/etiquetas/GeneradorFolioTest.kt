package com.mascrap.etiquetas

import com.mascrap.etiquetas.domain.GeneradorFolio
import org.junit.Assert.assertEquals
import org.junit.Test

class GeneradorFolioTest {

    @Test
    fun `sin folios previos empieza en 1`() {
        assertEquals("M-2026-00001", GeneradorFolio.siguiente(null, 2026))
    }

    @Test
    fun `incrementa el consecutivo del mismo anio`() {
        assertEquals("M-2026-00043", GeneradorFolio.siguiente("M-2026-00042", 2026))
    }

    @Test
    fun `reinicia al cambiar de anio`() {
        assertEquals("M-2027-00001", GeneradorFolio.siguiente("M-2026-00999", 2027))
    }

    @Test
    fun `ignora folios escritos a mano`() {
        assertEquals("M-2026-00001", GeneradorFolio.siguiente("LOTE-ABC", 2026))
    }
}
