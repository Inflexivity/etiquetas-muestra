package com.mascrap.etiquetas.ui.historial

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File
import java.time.LocalDate

/** Guarda el CSV en la caché de la app y abre el menú de Android para mandarlo (correo, Drive, WhatsApp…). */
object CompartirCsv {
    fun compartir(context: Context, csv: String) {
        val carpeta = File(context.cacheDir, "exportaciones").apply { mkdirs() }
        val archivo = File(carpeta, "etiquetas_${LocalDate.now()}.csv")
        // La marca BOM hace que Excel abra bien los acentos.
        archivo.writeText("\uFEFF" + csv, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.archivos", archivo)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Etiquetas de muestra ${LocalDate.now()}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Exportar historial"))
    }
}
