package com.mascrap.etiquetas.ui.configuracion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mascrap.etiquetas.domain.ConfiguracionImpresora
import com.mascrap.etiquetas.domain.ConfiguracionRepository
import com.mascrap.etiquetas.domain.DispositivoBluetooth
import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.ImpresoraEtiquetas
import com.mascrap.etiquetas.domain.ImpresorasEmparejadas
import com.mascrap.etiquetas.domain.Reloj
import com.mascrap.etiquetas.domain.ResultadoImpresion
import com.mascrap.etiquetas.domain.TamanoEtiqueta
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ConfiguracionUiState(
    val config: ConfiguracionImpresora = ConfiguracionImpresora(),
    val dispositivos: List<DispositivoBluetooth> = emptyList(),
    val buscado: Boolean = false,
    val imprimiendoPrueba: Boolean = false,
    val mensaje: String? = null,
)

@HiltViewModel
class ConfiguracionViewModel @Inject constructor(
    private val configuracion: ConfiguracionRepository,
    private val emparejadas: ImpresorasEmparejadas,
    private val impresora: ImpresoraEtiquetas,
    private val reloj: Reloj,
) : ViewModel() {

    private val _estado = MutableStateFlow(ConfiguracionUiState())
    val estado: StateFlow<ConfiguracionUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            configuracion.configuracion.collect { c -> _estado.update { it.copy(config = c) } }
        }
    }

    /** Se llama cuando ya se concedió el permiso de Bluetooth. */
    fun buscarImpresoras() {
        val resultado = runCatching { emparejadas.listar() }
        _estado.update {
            it.copy(
                dispositivos = resultado.getOrDefault(emptyList()),
                buscado = true,
                mensaje = resultado.exceptionOrNull()?.let { "No se pudo leer el Bluetooth: falta el permiso" },
            )
        }
    }

    fun permisoDenegado() = _estado.update {
        it.copy(mensaje = "Sin el permiso de Bluetooth la app no puede hablar con la impresora")
    }

    fun elegir(dispositivo: DispositivoBluetooth) {
        viewModelScope.launch { configuracion.guardarImpresora(dispositivo) }
    }

    fun elegirTamano(tamano: TamanoEtiqueta) {
        viewModelScope.launch { configuracion.guardarTamano(tamano) }
    }

    fun cambiarQr(incluir: Boolean) {
        viewModelScope.launch { configuracion.guardarIncluirQr(incluir) }
    }

    fun imprimirPrueba() {
        val config = _estado.value.config
        if (!config.lista) {
            _estado.update { it.copy(mensaje = "Primero elige una impresora") }
            return
        }
        if (_estado.value.imprimiendoPrueba) return
        _estado.update { it.copy(imprimiendoPrueba = true) }
        viewModelScope.launch {
            val prueba = Etiqueta(
                folio = "PRUEBA",
                tipoMuestra = "Etiqueta de prueba",
                origen = config.tamano.nombre,
                analista = config.nombre.orEmpty(),
                fechaMillis = reloj.ahora(),
            )
            val mensaje = when (val r = impresora.imprimir(prueba, config)) {
                ResultadoImpresion.Exito -> "Etiqueta de prueba impresa"
                is ResultadoImpresion.Error -> r.mensaje
            }
            _estado.update { it.copy(imprimiendoPrueba = false, mensaje = mensaje) }
        }
    }

    fun mensajeMostrado() = _estado.update { it.copy(mensaje = null) }
}
