package com.mascrap.etiquetas

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mascrap.etiquetas.domain.ConfiguracionImpresora
import com.mascrap.etiquetas.domain.ConfiguracionRepository
import com.mascrap.etiquetas.domain.DispositivoBluetooth
import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.EtiquetaRepository
import com.mascrap.etiquetas.domain.ImpresoraEtiquetas
import com.mascrap.etiquetas.domain.Reloj
import com.mascrap.etiquetas.domain.ResultadoImpresion
import com.mascrap.etiquetas.domain.TamanoEtiqueta
import com.mascrap.etiquetas.ui.nueva.NuevaEtiquetaScreen
import com.mascrap.etiquetas.ui.nueva.NuevaEtiquetaViewModel
import com.mascrap.etiquetas.ui.theme.EtiquetasTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba la pantalla real con datos falsos: no necesita impresora ni Bluetooth. */
@RunWith(AndroidJUnit4::class)
class NuevaEtiquetaScreenTest {

    @get:Rule
    val compose = createComposeRule()

    private val impresas = mutableListOf<Etiqueta>()

    private val repo = object : EtiquetaRepository {
        val guardadas = MutableStateFlow<List<Etiqueta>>(emptyList())
        override fun observarHistorial(): Flow<List<Etiqueta>> = guardadas
        override suspend fun guardar(etiqueta: Etiqueta) { guardadas.value = guardadas.value + etiqueta }
        override suspend fun eliminar(id: Long) = Unit
        override suspend fun ultimoFolioAutomatico(): String? = guardadas.value.lastOrNull()?.folio
    }

    private val configuracion = object : ConfiguracionRepository {
        override val configuracion = flowOf(ConfiguracionImpresora(direccionMac = "00:11:22:33:44:55", nombre = "QL-1110NWB"))
        override suspend fun guardarImpresora(dispositivo: DispositivoBluetooth) = Unit
        override suspend fun guardarTamano(tamano: TamanoEtiqueta) = Unit
        override suspend fun guardarIncluirQr(incluir: Boolean) = Unit
    }

    private val impresora = object : ImpresoraEtiquetas {
        override suspend fun imprimir(etiqueta: Etiqueta, config: ConfiguracionImpresora): ResultadoImpresion {
            impresas += etiqueta
            return ResultadoImpresion.Exito
        }
    }

    private fun mostrar() {
        val vm = NuevaEtiquetaViewModel(repo, configuracion, impresora, Reloj { 1_798_000_000_000 })
        compose.setContent {
            EtiquetasTheme { NuevaEtiquetaScreen(SnackbarHostState(), irAConfiguracion = {}, viewModel = vm) }
        }
    }

    @Test
    fun sinTipoDeMuestraMuestraElError() {
        mostrar()
        compose.onNodeWithText("Imprimir").performClick()
        compose.onNodeWithText("Escribe el tipo de muestra").assertIsDisplayed()
        assertEquals(0, impresas.size)
    }

    @Test
    fun imprimeYPreparaElSiguienteFolio() {
        mostrar()
        compose.onNodeWithText("Tipo de muestra *").performTextInput("Agua residual")
        compose.onNodeWithText("Imprimir").performClick()
        compose.waitUntil(timeoutMillis = 5_000) { impresas.isNotEmpty() }

        assertEquals("Agua residual", impresas.single().tipoMuestra)
        compose.onNodeWithText("M-2026-00002").assertIsDisplayed()
    }
}
