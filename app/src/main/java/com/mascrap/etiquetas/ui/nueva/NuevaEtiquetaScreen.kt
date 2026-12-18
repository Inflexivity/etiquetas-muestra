package com.mascrap.etiquetas.ui.nueva

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mascrap.etiquetas.ui.componentes.VistaPreviaEtiqueta

@Composable
fun NuevaEtiquetaScreen(
    snackbar: SnackbarHostState,
    irAConfiguracion: () -> Unit,
    viewModel: NuevaEtiquetaViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!estado.impresora.lista) {
            AvisoSinImpresora(irAConfiguracion)
        }

        Text("Vista previa · ${estado.impresora.tamano.nombre}", style = MaterialTheme.typography.labelLarge)
        val etiqueta = remember(estado.folio, estado.tipoMuestra, estado.origen, estado.analista) {
            viewModel.etiquetaActual()
        }
        VistaPreviaEtiqueta(etiqueta, estado.impresora.tamano, estado.impresora.incluirQr)

        OutlinedTextField(
            value = estado.folio,
            onValueChange = viewModel::onFolio,
            label = { Text("Folio *") },
            isError = estado.errorFolio,
            supportingText = { Text(if (estado.errorFolio) "El folio es obligatorio" else "Se genera solo; puedes cambiarlo") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = estado.tipoMuestra,
            onValueChange = viewModel::onTipoMuestra,
            label = { Text("Tipo de muestra *") },
            isError = estado.errorTipoMuestra,
            supportingText = if (estado.errorTipoMuestra) ({ Text("Escribe el tipo de muestra") }) else null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = estado.origen,
            onValueChange = viewModel::onOrigen,
            label = { Text("Origen o cliente") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = estado.analista,
            onValueChange = viewModel::onAnalista,
            label = { Text("Analista") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth(),
        )

        SelectorCopias(estado.copias, viewModel::onCopias)

        Spacer(Modifier.height(4.dp))
        Button(
            onClick = viewModel::imprimir,
            enabled = !estado.imprimiendo,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            if (estado.imprimiendo) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
                Text("Imprimiendo…")
            } else {
                Icon(Icons.Default.Print, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (estado.copias == 1) "Imprimir" else "Imprimir ${estado.copias} copias")
            }
        }
    }
}

@Composable
private fun SelectorCopias(copias: Int, onCopias: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text("Copias", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        FilledTonalIconButton(onClick = { onCopias(copias - 1) }, enabled = copias > 1) {
            Icon(Icons.Default.Remove, contentDescription = "Menos copias")
        }
        Text(
            "$copias",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        FilledTonalIconButton(
            onClick = { onCopias(copias + 1) },
            enabled = copias < NuevaEtiquetaViewModel.MAX_COPIAS,
        ) {
            Icon(Icons.Default.Add, contentDescription = "Más copias")
        }
    }
}

@Composable
private fun AvisoSinImpresora(irAConfiguracion: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.width(12.dp))
            Text(
                "No hay impresora configurada",
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f),
            )
            TextButton(onClick = irAConfiguracion) { Text("Configurar") }
        }
    }
}
