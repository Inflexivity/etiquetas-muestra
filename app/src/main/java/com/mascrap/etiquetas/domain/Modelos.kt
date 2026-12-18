package com.mascrap.etiquetas.domain

/** Una etiqueta de muestra tal como se imprime y se guarda en el historial. */
data class Etiqueta(
    val id: Long = 0,
    val folio: String,
    val tipoMuestra: String,
    val origen: String,
    val analista: String,
    val fechaMillis: Long,
    val copias: Int = 1,
)

/**
 * Etiquetas troqueladas DK compatibles con la QL-1110NWB.
 * [anchoMm] es el ancho de la cinta y [largoMm] el largo en la dirección en que sale la etiqueta.
 */
enum class TamanoEtiqueta(val nombre: String, val anchoMm: Int, val largoMm: Int) {
    DC_17x54("17 × 54 mm (DK-11204)", 17, 54),
    DC_29x90("29 × 90 mm (DK-11201)", 29, 90),
    DC_62x29("62 × 29 mm (DK-11209)", 62, 29),
    DC_62x100("62 × 100 mm (DK-11202)", 62, 100);

    /** El texto se dibuja a lo largo del lado más largo; si ese lado es el de salida, hay que girar 90°. */
    val requiereGiro: Boolean get() = largoMm > anchoMm
}

data class ConfiguracionImpresora(
    val direccionMac: String? = null,
    val nombre: String? = null,
    val tamano: TamanoEtiqueta = TamanoEtiqueta.DC_17x54,
    /** Agrega un código QR con el folio para escanearlo en el laboratorio. */
    val incluirQr: Boolean = true,
) {
    val lista: Boolean get() = direccionMac != null
}

data class DispositivoBluetooth(val nombre: String, val direccionMac: String) {
    val pareceBrotherQl: Boolean get() = nombre.startsWith("QL-", ignoreCase = true)
}

sealed interface ResultadoImpresion {
    data object Exito : ResultadoImpresion
    data class Error(val mensaje: String) : ResultadoImpresion
}

/** Permite controlar la hora en los tests. */
fun interface Reloj {
    fun ahora(): Long
}
