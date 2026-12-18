package com.mascrap.etiquetas.ui.historial

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mascrap.etiquetas.domain.Etiqueta
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

@Composable
fun HistorialScreen(
    snackbar: SnackbarHostState,
    viewModel: HistorialViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    var porEliminar by remember { mutableStateOf<Etiqueta?>(null) }
    val context = LocalContext.current

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            viewModel.mensajeMostrado()
        }
    }

    if (estado.etiquetas.isEmpty()) {
        Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
            Text(
                "Aquí aparecerán las etiquetas que imprimas",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                OutlinedButton(
                    onClick = { CompartirCsv.compartir(context, viewModel.csv()) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.IosShare, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Exportar ${estado.etiquetas.size} etiquetas a CSV")
                }
            }
            items(estado.etiquetas, key = { it.id }) { etiqueta ->
                FilaEtiqueta(
                    etiqueta = etiqueta,
                    reimprimiendo = estado.reimprimiendoId == etiqueta.id,
                    onReimprimir = { viewModel.reimprimir(etiqueta) },
                    onEliminar = { porEliminar = etiqueta },
                )
            }
        }
    }

    porEliminar?.let { etiqueta ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("¿Eliminar ${etiqueta.folio}?") },
            text = { Text("Solo se borra del historial de este teléfono.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.eliminar(etiqueta)
                    porEliminar = null
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun FilaEtiqueta(
    etiqueta: Etiqueta,
    reimprimiendo: Boolean,
    onReimprimir: () -> Unit,
    onEliminar: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(etiqueta.folio, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(etiqueta.tipoMuestra, style = MaterialTheme.typography.bodyMedium)
                val detalle = listOf(etiqueta.origen, etiqueta.analista).filter { it.isNotBlank() }.joinToString(" · ")
                if (detalle.isNotEmpty()) {
                    Text(detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    Instant.ofEpochMilli(etiqueta.fechaMillis).atZone(ZoneId.systemDefault()).format(formatoFecha) +
                        if (etiqueta.copias > 1) " · ${etiqueta.copias} copias" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (reimprimiendo) {
                CircularProgressIndicator(Modifier.padding(12.dp).size(24.dp), strokeWidth = 2.dp)
            } else {
                IconButton(onClick = onReimprimir) { Icon(Icons.Default.Print, contentDescription = "Reimprimir") }
            }
            IconButton(onClick = onEliminar) { Icon(Icons.Default.Delete, contentDescription = "Eliminar") }
        }
    }
}
