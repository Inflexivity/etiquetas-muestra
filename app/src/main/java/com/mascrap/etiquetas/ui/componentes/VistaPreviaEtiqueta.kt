package com.mascrap.etiquetas.ui.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.mascrap.etiquetas.domain.Etiqueta
import com.mascrap.etiquetas.domain.TamanoEtiqueta
import com.mascrap.etiquetas.impresion.RenderizadorEtiqueta

/** Muestra exactamente la imagen que se manda a la impresora. */
@Composable
fun VistaPreviaEtiqueta(
    etiqueta: Etiqueta,
    tamano: TamanoEtiqueta,
    incluirQr: Boolean,
    modifier: Modifier = Modifier,
) {
    val imagen = remember(etiqueta, tamano, incluirQr) {
        RenderizadorEtiqueta.renderizar(etiqueta, tamano, incluirQr).asImageBitmap()
    }
    val forma = RoundedCornerShape(8.dp)
    Image(
        bitmap = imagen,
        contentDescription = "Vista previa de la etiqueta ${etiqueta.folio}",
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(imagen.width.toFloat() / imagen.height)
            .clip(forma)
            .border(1.dp, MaterialTheme.colorScheme.outline, forma),
    )
}
