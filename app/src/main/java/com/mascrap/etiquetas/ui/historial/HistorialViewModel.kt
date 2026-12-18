package com.mascrap.etiquetas.ui.historial

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mascrap.etiquetas.domain.ConfiguracionRepository
import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.EtiquetaRepository
import com.mascrap.etiquetas.domain.ExportadorCsv
import com.mascrap.etiquetas.domain.ImpresoraEtiquetas
import com.mascrap.etiquetas.domain.ResultadoImpresion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HistorialUiState(
    val etiquetas: List<Etiqueta> = emptyList(),
    val reimprimiendoId: Long? = null,
    val mensaje: String? = null,
)

@HiltViewModel
class HistorialViewModel @Inject constructor(
    private val repositorio: EtiquetaRepository,
    private val configuracion: ConfiguracionRepository,
    private val impresora: ImpresoraEtiquetas,
) : ViewModel() {

    private val accion = MutableStateFlow(HistorialUiState())

    val estado: StateFlow<HistorialUiState> =
        combine(repositorio.observarHistorial(), accion) { lista, a -> a.copy(etiquetas = lista) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistorialUiState())

    fun reimprimir(etiqueta: Etiqueta) {
        if (accion.value.reimprimiendoId != null) return
        accion.update { it.copy(reimprimiendoId = etiqueta.id) }
        viewModelScope.launch {
            val config = configuracion.configuracion.first()
            val mensaje = if (!config.lista) {
                "Primero elige una impresora en Configuración"
            } else {
                when (val r = impresora.imprimir(etiqueta.copy(copias = 1), config)) {
                    ResultadoImpresion.Exito -> "Etiqueta ${etiqueta.folio} reimpresa"
                    is ResultadoImpresion.Error -> r.mensaje
                }
            }
            accion.update { it.copy(reimprimiendoId = null, mensaje = mensaje) }
        }
    }

    fun eliminar(etiqueta: Etiqueta) {
        viewModelScope.launch { repositorio.eliminar(etiqueta.id) }
    }

    /** El historial completo en CSV, listo para compartir. */
    fun csv(): String = ExportadorCsv.aCsv(estado.value.etiquetas)

    fun mensajeMostrado() = accion.update { it.copy(mensaje = null) }
}
