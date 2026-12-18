package com.mascrap.etiquetas.ui.nueva

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mascrap.etiquetas.domain.ConfiguracionImpresora
import com.mascrap.etiquetas.domain.ConfiguracionRepository
import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.EtiquetaRepository
import com.mascrap.etiquetas.domain.GeneradorFolio
import com.mascrap.etiquetas.domain.ImpresoraEtiquetas
import com.mascrap.etiquetas.domain.Reloj
import com.mascrap.etiquetas.domain.ResultadoImpresion
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

data class NuevaEtiquetaUiState(
    val folio: String = "",
    val tipoMuestra: String = "",
    val origen: String = "",
    val analista: String = "",
    val copias: Int = 1,
    val errorFolio: Boolean = false,
    val errorTipoMuestra: Boolean = false,
    val imprimiendo: Boolean = false,
    val mensaje: String? = null,
    val impresora: ConfiguracionImpresora = ConfiguracionImpresora(),
)

@HiltViewModel
class NuevaEtiquetaViewModel @Inject constructor(
    private val etiquetas: EtiquetaRepository,
    private val configuracion: ConfiguracionRepository,
    private val impresora: ImpresoraEtiquetas,
    private val reloj: Reloj,
) : ViewModel() {

    private val _estado = MutableStateFlow(NuevaEtiquetaUiState())
    val estado: StateFlow<NuevaEtiquetaUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch { _estado.update { it.copy(folio = siguienteFolio()) } }
        viewModelScope.launch {
            configuracion.configuracion.collect { config -> _estado.update { it.copy(impresora = config) } }
        }
    }

    fun onFolio(valor: String) = _estado.update { it.copy(folio = valor, errorFolio = false) }
    fun onTipoMuestra(valor: String) = _estado.update { it.copy(tipoMuestra = valor, errorTipoMuestra = false) }
    fun onOrigen(valor: String) = _estado.update { it.copy(origen = valor) }
    fun onAnalista(valor: String) = _estado.update { it.copy(analista = valor) }
    fun onCopias(valor: Int) = _estado.update { it.copy(copias = valor.coerceIn(1, MAX_COPIAS)) }
    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }

    /** La etiqueta tal como se vería si se imprimiera ahora (también la usa la vista previa). */
    fun etiquetaActual(): Etiqueta = with(_estado.value) {
        Etiqueta(
            folio = folio.trim(),
            tipoMuestra = tipoMuestra.trim(),
            origen = origen.trim(),
            analista = analista.trim(),
            fechaMillis = reloj.ahora(),
            copias = copias,
        )
    }

    fun imprimir() {
        val actual = _estado.value
        if (actual.imprimiendo) return

        val faltaFolio = actual.folio.isBlank()
        val faltaTipo = actual.tipoMuestra.isBlank()
        if (faltaFolio || faltaTipo) {
            _estado.update {
                it.copy(errorFolio = faltaFolio, errorTipoMuestra = faltaTipo, mensaje = "Completa los campos obligatorios")
            }
            return
        }
        if (!actual.impresora.lista) {
            _estado.update { it.copy(mensaje = "Primero elige una impresora en Configuración") }
            return
        }

        val etiqueta = etiquetaActual()
        _estado.update { it.copy(imprimiendo = true) }
        viewModelScope.launch {
            when (val resultado = impresora.imprimir(etiqueta, actual.impresora)) {
                ResultadoImpresion.Exito -> {
                    etiquetas.guardar(etiqueta)
                    // Se conservan tipo, origen y analista: normalmente se etiqueta un lote parecido.
                    val siguiente = siguienteFolio()
                    _estado.update {
                        it.copy(imprimiendo = false, folio = siguiente, copias = 1, mensaje = "Etiqueta ${etiqueta.folio} impresa")
                    }
                }
                is ResultadoImpresion.Error -> _estado.update {
                    it.copy(imprimiendo = false, mensaje = resultado.mensaje)
                }
            }
        }
    }

    private suspend fun siguienteFolio(): String {
        val anio = Instant.ofEpochMilli(reloj.ahora()).atZone(ZoneId.systemDefault()).year
        return GeneradorFolio.siguiente(etiquetas.ultimoFolioAutomatico(), anio)
    }

    companion object {
        const val MAX_COPIAS = 50
    }
}
