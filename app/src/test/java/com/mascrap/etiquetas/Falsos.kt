package com.mascrap.etiquetas

import com.mascrap.etiquetas.domain.ConfiguracionImpresora
import com.mascrap.etiquetas.domain.ConfiguracionRepository
import com.mascrap.etiquetas.domain.DispositivoBluetooth
import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.EtiquetaRepository
import com.mascrap.etiquetas.domain.ImpresoraEtiquetas
import com.mascrap.etiquetas.domain.ResultadoImpresion
import com.mascrap.etiquetas.domain.TamanoEtiqueta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

class EtiquetaRepositoryFalso : EtiquetaRepository {
    val guardadas = MutableStateFlow<List<Etiqueta>>(emptyList())
    override fun observarHistorial(): Flow<List<Etiqueta>> = guardadas
    override suspend fun guardar(etiqueta: Etiqueta) {
        guardadas.update { it + etiqueta.copy(id = it.size + 1L) }
    }
    override suspend fun eliminar(id: Long) = guardadas.update { lista -> lista.filterNot { it.id == id } }
    override suspend fun ultimoFolioAutomatico(): String? =
        guardadas.value.lastOrNull { it.folio.startsWith("M-") }?.folio
}

class ConfiguracionRepositoryFalso(inicial: ConfiguracionImpresora = ConfiguracionImpresora()) : ConfiguracionRepository {
    private val estado = MutableStateFlow(inicial)
    override val configuracion: Flow<ConfiguracionImpresora> = estado
    override suspend fun guardarImpresora(dispositivo: DispositivoBluetooth) =
        estado.update { it.copy(direccionMac = dispositivo.direccionMac, nombre = dispositivo.nombre) }
    override suspend fun guardarTamano(tamano: TamanoEtiqueta) = estado.update { it.copy(tamano = tamano) }
    override suspend fun guardarIncluirQr(incluir: Boolean) = estado.update { it.copy(incluirQr = incluir) }
}

class ImpresoraFalsa(var respuesta: ResultadoImpresion = ResultadoImpresion.Exito) : ImpresoraEtiquetas {
    val impresas = mutableListOf<Etiqueta>()
    override suspend fun imprimir(etiqueta: Etiqueta, config: ConfiguracionImpresora): ResultadoImpresion {
        if (respuesta == ResultadoImpresion.Exito) impresas += etiqueta
        return respuesta
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ReglaDispatcherPrincipal(
    private val dispatcher: TestDispatcher = UnconfinedTestDispatcher(),
) : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}
