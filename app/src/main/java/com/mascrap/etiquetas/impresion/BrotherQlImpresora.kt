package com.mascrap.etiquetas.impresion

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.brother.sdk.lmprinter.Channel
import com.brother.sdk.lmprinter.OpenChannelError
import com.brother.sdk.lmprinter.PrintError
import com.brother.sdk.lmprinter.PrinterDriverGenerator
import com.brother.sdk.lmprinter.PrinterModel
import com.brother.sdk.lmprinter.setting.PrintImageSettings
import com.brother.sdk.lmprinter.setting.QLPrintSettings
import com.mascrap.etiquetas.domain.ConfiguracionImpresora
import com.mascrap.etiquetas.domain.DispositivoBluetooth
import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.ImpresoraEtiquetas
import com.mascrap.etiquetas.domain.ImpresorasEmparejadas
import com.mascrap.etiquetas.domain.ResultadoImpresion
import com.mascrap.etiquetas.domain.TamanoEtiqueta
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

fun tienePermisoBluetooth(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
        PackageManager.PERMISSION_GRANTED

/**
 * Imprime con el SDK oficial de Brother (v4) por Bluetooth clásico.
 * Es la única clase de la app que conoce el SDK: si mañana cambian de impresora,
 * solo se escribe otra implementación de [ImpresoraEtiquetas].
 */
@Singleton
class BrotherQlImpresora @Inject constructor(
    @ApplicationContext private val context: Context,
) : ImpresoraEtiquetas {

    // La impresora atiende un trabajo a la vez: evitamos abrir dos canales si tocan "Imprimir" dos veces.
    private val candado = Mutex()

    @SuppressLint("MissingPermission")
    override suspend fun imprimir(
        etiqueta: Etiqueta,
        config: ConfiguracionImpresora,
    ): ResultadoImpresion = candado.withLock {
        withContext(Dispatchers.IO) {
            val mac = config.direccionMac
                ?: return@withContext ResultadoImpresion.Error("Elige una impresora en Configuración")
            if (!tienePermisoBluetooth(context)) {
                return@withContext ResultadoImpresion.Error("Falta el permiso de Bluetooth. Ve a Configuración.")
            }
            val adaptador = context.getSystemService(BluetoothManager::class.java)?.adapter
                ?: return@withContext ResultadoImpresion.Error("Este teléfono no tiene Bluetooth")
            if (!adaptador.isEnabled) {
                return@withContext ResultadoImpresion.Error("Activa el Bluetooth")
            }

            val canal = Channel.newBluetoothChannel(mac, adaptador)
            val generado = PrinterDriverGenerator.openChannel(canal)
            if (generado.error.code != OpenChannelError.ErrorCode.NoError) {
                return@withContext ResultadoImpresion.Error(
                    "No se pudo conectar con ${config.nombre ?: "la impresora"} (${generado.error.code}). " +
                        "Revisa que esté encendida y emparejada.",
                )
            }
            val driver = generado.driver
            try {
                val ajustes = QLPrintSettings(PrinterModel.QL_1110NWB).apply {
                    labelSize = config.tamano.aBrother()
                    workPath = context.filesDir.absolutePath
                    isAutoCut = true
                    numCopies = etiqueta.copias
                    scaleMode = PrintImageSettings.ScaleMode.FitPageAspect
                    // Si el texto sale atravesado en tu rollo, cambia Rotate90 por Rotate270.
                    imageRotation = if (config.tamano.requiereGiro) {
                        PrintImageSettings.Rotation.Rotate90
                    } else {
                        PrintImageSettings.Rotation.Rotate0
                    }
                }
                val imagen = RenderizadorEtiqueta.renderizar(etiqueta, config.tamano, config.incluirQr)
                val error = driver.printImage(imagen, ajustes)
                imagen.recycle()
                if (error.code == PrintError.ErrorCode.NoError) {
                    ResultadoImpresion.Exito
                } else {
                    ResultadoImpresion.Error("La impresora respondió: ${error.code}")
                }
            } catch (e: SecurityException) {
                ResultadoImpresion.Error("Falta el permiso de Bluetooth. Ve a Configuración.")
            } finally {
                driver.closeChannel()
            }
        }
    }
}

fun TamanoEtiqueta.aBrother(): QLPrintSettings.LabelSize = when (this) {
    TamanoEtiqueta.DC_17x54 -> QLPrintSettings.LabelSize.DieCutW17H54
    TamanoEtiqueta.DC_29x90 -> QLPrintSettings.LabelSize.DieCutW29H90
    TamanoEtiqueta.DC_62x29 -> QLPrintSettings.LabelSize.DieCutW62H29
    TamanoEtiqueta.DC_62x100 -> QLPrintSettings.LabelSize.DieCutW62H100
}

@Singleton
class ImpresorasEmparejadasBluetooth @Inject constructor(
    @ApplicationContext private val context: Context,
) : ImpresorasEmparejadas {

    @SuppressLint("MissingPermission")
    override fun listar(): List<DispositivoBluetooth> {
        if (!tienePermisoBluetooth(context)) throw SecurityException("Falta BLUETOOTH_CONNECT")
        val adaptador = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return emptyList()
        return adaptador.bondedDevices.orEmpty()
            .map { DispositivoBluetooth(nombre = it.name ?: it.address, direccionMac = it.address) }
            .sortedWith(compareByDescending<DispositivoBluetooth> { it.pareceBrotherQl }.thenBy { it.nombre })
    }
}
