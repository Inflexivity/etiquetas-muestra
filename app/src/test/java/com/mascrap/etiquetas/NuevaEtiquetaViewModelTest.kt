package com.mascrap.etiquetas

import com.mascrap.etiquetas.domain.ConfiguracionImpresora
import com.mascrap.etiquetas.domain.Reloj
import com.mascrap.etiquetas.domain.ResultadoImpresion
import com.mascrap.etiquetas.ui.nueva.NuevaEtiquetaViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class NuevaEtiquetaViewModelTest {

    @get:Rule
    val reglaMain = ReglaDispatcherPrincipal()

    private val repo = EtiquetaRepositoryFalso()
    private val impresora = ImpresoraFalsa()
    private val reloj = Reloj {
        LocalDateTime.of(2026, 12, 18, 9, 30).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    private val conImpresora = ConfiguracionRepositoryFalso(
        ConfiguracionImpresora(direccionMac = "00:11:22:33:44:55", nombre = "QL-1110NWB"),
    )

    private fun crear(config: ConfiguracionRepositoryFalso = conImpresora) =
        NuevaEtiquetaViewModel(repo, config, impresora, reloj)

    @Test
    fun `propone el primer folio del anio`() {
        assertEquals("M-2026-00001", crear().estado.value.folio)
    }

    @Test
    fun `no imprime si falta el tipo de muestra`() = runTest {
        val vm = crear()
        vm.imprimir()
        assertTrue(vm.estado.value.errorTipoMuestra)
        assertTrue(impresora.impresas.isEmpty())
    }

    @Test
    fun `no imprime si no hay impresora configurada`() = runTest {
        val vm = crear(ConfiguracionRepositoryFalso())
        vm.onTipoMuestra("Agua residual")
        vm.imprimir()
        assertEquals("Primero elige una impresora en Configuración", vm.estado.value.mensaje)
        assertTrue(impresora.impresas.isEmpty())
    }

    @Test
    fun `al imprimir guarda en el historial y avanza el folio`() = runTest {
        val vm = crear()
        vm.onTipoMuestra("  Agua residual ")
        vm.onOrigen("Planta norte")
        vm.onCopias(3)
        vm.imprimir()

        val impresa = impresora.impresas.single()
        assertEquals("M-2026-00001", impresa.folio)
        assertEquals("Agua residual", impresa.tipoMuestra)
        assertEquals(3, impresa.copias)
        assertEquals(1, repo.guardadas.value.size)

        val estado = vm.estado.value
        assertEquals("M-2026-00002", estado.folio)
        assertEquals("  Agua residual ", estado.tipoMuestra) // se conserva para el siguiente lote
        assertEquals(1, estado.copias)
        assertFalse(estado.imprimiendo)
    }

    @Test
    fun `si la impresora falla no guarda ni avanza el folio`() = runTest {
        impresora.respuesta = ResultadoImpresion.Error("Tapa abierta")
        val vm = crear()
        vm.onTipoMuestra("Suelo")
        vm.imprimir()

        assertTrue(repo.guardadas.value.isEmpty())
        assertEquals("M-2026-00001", vm.estado.value.folio)
        assertEquals("Tapa abierta", vm.estado.value.mensaje)
    }

    @Test
    fun `las copias se limitan entre 1 y 50`() {
        val vm = crear()
        vm.onCopias(0)
        assertEquals(1, vm.estado.value.copias)
        vm.onCopias(500)
        assertEquals(NuevaEtiquetaViewModel.MAX_COPIAS, vm.estado.value.copias)
    }
}
