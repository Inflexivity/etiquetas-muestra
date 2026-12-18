package com.mascrap.etiquetas.domain

import kotlinx.coroutines.flow.Flow

/**
 * Las capas de UI solo conocen estas interfaces. Las implementaciones reales
 * (Room, DataStore, SDK de Brother) se inyectan con Hilt y en los tests se usan versiones falsas.
 */
interface EtiquetaRepository {
    fun observarHistorial(): Flow<List<Etiqueta>>
    suspend fun guardar(etiqueta: Etiqueta)
    suspend fun eliminar(id: Long)
    suspend fun ultimoFolioAutomatico(): String?
}

interface ConfiguracionRepository {
    val configuracion: Flow<ConfiguracionImpresora>
    suspend fun guardarImpresora(dispositivo: DispositivoBluetooth)
    suspend fun guardarTamano(tamano: TamanoEtiqueta)
    suspend fun guardarIncluirQr(incluir: Boolean)
}

interface ImpresoraEtiquetas {
    suspend fun imprimir(etiqueta: Etiqueta, config: ConfiguracionImpresora): ResultadoImpresion
}

interface ImpresorasEmparejadas {
    /** Dispositivos ya emparejados en Ajustes > Bluetooth. Lanza SecurityException si falta el permiso. */
    fun listar(): List<DispositivoBluetooth>
}
