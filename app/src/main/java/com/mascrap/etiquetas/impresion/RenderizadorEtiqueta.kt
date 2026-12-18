package com.mascrap.etiquetas.impresion

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.TamanoEtiqueta
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Dibuja la etiqueta como imagen en blanco y negro a 300 dpi (la resolución de la QL-1110NWB).
 * Se usa la misma imagen para la vista previa y para imprimir, así lo que ves es lo que sale.
 * El texto siempre corre a lo largo del lado más largo de la etiqueta.
 */
object RenderizadorEtiqueta {
    private const val DPI = 300f
    private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    fun renderizar(etiqueta: Etiqueta, tamano: TamanoEtiqueta): Bitmap {
        val anchoPx = mmAPx(max(tamano.anchoMm, tamano.largoMm))
        val altoPx = mmAPx(min(tamano.anchoMm, tamano.largoMm))
        val bitmap = Bitmap.createBitmap(anchoPx, altoPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.WHITE)

        val margen = altoPx * 0.07f
        val anchoUtil = anchoPx - 2 * margen
        val fecha = Instant.ofEpochMilli(etiqueta.fechaMillis)
            .atZone(ZoneId.systemDefault())
            .format(formatoFecha)
        val pie = listOf(fecha, etiqueta.analista).filter { it.isNotBlank() }.joinToString(" · ")

        // Proporciones pensadas para 17 mm de alto; en etiquetas más grandes se escalan solas.
        val lineas = listOf(
            Linea(etiqueta.folio, altoPx * 0.28f, negrita = true),
            Linea(etiqueta.tipoMuestra, altoPx * 0.18f, negrita = true),
            Linea(etiqueta.origen, altoPx * 0.15f, negrita = false),
            Linea(pie, altoPx * 0.13f, negrita = false),
        )
        val separacion = altoPx * 0.04f

        var arriba = margen
        for (linea in lineas) {
            if (linea.texto.isNotBlank()) {
                val pincel = pincel(linea.tamano, linea.negrita)
                ajustarAlAncho(pincel, linea.texto, anchoUtil)
                val texto = TextUtils.ellipsize(linea.texto, pincel, anchoUtil, TextUtils.TruncateAt.END).toString()
                canvas.drawText(texto, margen, arriba - pincel.ascent(), pincel)
            }
            arriba += linea.tamano + separacion
        }
        return bitmap
    }

    private data class Linea(val texto: String, val tamano: Float, val negrita: Boolean)

    private fun pincel(tamano: Float, negrita: Boolean) = TextPaint(TextPaint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        textSize = tamano
        typeface = if (negrita) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
    }

    /** Reduce la letra hasta un 30 % si el texto no cabe; si aún así no cabe, se corta con "…". */
    private fun ajustarAlAncho(pincel: TextPaint, texto: String, anchoMax: Float) {
        val minimo = pincel.textSize * 0.7f
        while (pincel.measureText(texto) > anchoMax && pincel.textSize > minimo) {
            pincel.textSize -= 1f
        }
    }

    private fun mmAPx(mm: Int): Int = (mm / 25.4f * DPI).roundToInt()
}
