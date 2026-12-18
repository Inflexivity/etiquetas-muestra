package com.mascrap.etiquetas.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mascrap.etiquetas.data.local.EtiquetaDao
import com.mascrap.etiquetas.data.local.aDominio
import com.mascrap.etiquetas.data.local.aEntidad
import com.mascrap.etiquetas.domain.ConfiguracionImpresora
import com.mascrap.etiquetas.domain.ConfiguracionRepository
import com.mascrap.etiquetas.domain.DispositivoBluetooth
import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.EtiquetaRepository
import com.mascrap.etiquetas.domain.TamanoEtiqueta
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomEtiquetaRepository @Inject constructor(
    private val dao: EtiquetaDao,
) : EtiquetaRepository {
    override fun observarHistorial(): Flow<List<Etiqueta>> =
        dao.observarTodas().map { lista -> lista.map { it.aDominio() } }

    override suspend fun guardar(etiqueta: Etiqueta) {
        dao.insertar(etiqueta.copy(id = 0).aEntidad())
    }

    override suspend fun eliminar(id: Long) = dao.eliminar(id)

    override suspend fun ultimoFolioAutomatico(): String? = dao.ultimoFolioAutomatico()
}

private val Context.dataStore by preferencesDataStore(name = "configuracion_impresora")

@Singleton
class DataStoreConfiguracionRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) : ConfiguracionRepository {

    private object Claves {
        val MAC = stringPreferencesKey("mac")
        val NOMBRE = stringPreferencesKey("nombre")
        val TAMANO = stringPreferencesKey("tamano")
        val QR = booleanPreferencesKey("incluir_qr")
    }

    override val configuracion: Flow<ConfiguracionImpresora> = context.dataStore.data.map { prefs ->
        ConfiguracionImpresora(
            direccionMac = prefs[Claves.MAC],
            nombre = prefs[Claves.NOMBRE],
            tamano = prefs[Claves.TAMANO]
                ?.let { nombre -> TamanoEtiqueta.entries.firstOrNull { it.name == nombre } }
                ?: TamanoEtiqueta.DC_17x54,
            incluirQr = prefs[Claves.QR] ?: true,
        )
    }

    override suspend fun guardarImpresora(dispositivo: DispositivoBluetooth) {
        context.dataStore.edit {
            it[Claves.MAC] = dispositivo.direccionMac
            it[Claves.NOMBRE] = dispositivo.nombre
        }
    }

    override suspend fun guardarTamano(tamano: TamanoEtiqueta) {
        context.dataStore.edit { it[Claves.TAMANO] = tamano.name }
    }

    override suspend fun guardarIncluirQr(incluir: Boolean) {
        context.dataStore.edit { it[Claves.QR] = incluir }
    }
}
