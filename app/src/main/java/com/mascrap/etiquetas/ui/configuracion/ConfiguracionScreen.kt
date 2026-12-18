package com.mascrap.etiquetas.ui.configuracion

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mascrap.etiquetas.domain.TamanoEtiqueta
import com.mascrap.etiquetas.impresion.tienePermisoBluetooth

@Composable
fun ConfiguracionScreen(
    snackbar: SnackbarHostState,
    viewModel: ConfiguracionViewModel = hiltViewModel(),
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) viewModel.buscarImpresoras() else viewModel.permisoDenegado()
    }
    val buscar = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !tienePermisoBluetooth(context)) {
            pedirPermiso.launch(Manifest.permission.BLUETOOTH_CONNECT)
        } else {
            viewModel.buscarImpresoras()
        }
    }

    LaunchedEffect(Unit) { if (tienePermisoBluetooth(context)) viewModel.buscarImpresoras() }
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("Impresora", style = MaterialTheme.typography.titleMedium)
        Text(
            "Primero empareja la QL-1110NWB en Ajustes > Bluetooth del teléfono; luego elígela aquí.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (estado.dispositivos.isEmpty()) {
            Text(
                if (estado.buscado) "No hay dispositivos emparejados" else "Toca \"Buscar\" para ver las impresoras emparejadas",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(vertical = 8.dp),
            )
        }
        estado.dispositivos.forEach { dispositivo ->
            FilaOpcion(
                texto = dispositivo.nombre,
                detalle = dispositivo.direccionMac,
                seleccionado = dispositivo.direccionMac == estado.config.direccionMac,
                onClick = { viewModel.elegir(dispositivo) },
                icono = { Icon(Icons.Default.Bluetooth, contentDescription = null) },
            )
        }
        OutlinedButton(onClick = buscar, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (estado.buscado) "Buscar de nuevo" else "Buscar impresoras")
        }

        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        Text("Tamaño de etiqueta", style = MaterialTheme.typography.titleMedium)
        TamanoEtiqueta.entries.forEach { tamano ->
            FilaOpcion(
                texto = tamano.nombre,
                detalle = null,
                seleccionado = tamano == estado.config.tamano,
                onClick = { viewModel.elegirTamano(tamano) },
            )
        }

        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(value = estado.config.incluirQr, onValueChange = viewModel::cambiarQr, role = Role.Switch)
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text("Código QR con el folio", style = MaterialTheme.typography.bodyLarge)
                Text(
                    "Permite escanear la muestra con la cámara o un lector",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = estado.config.incluirQr, onCheckedChange = null)
        }

        HorizontalDivider(Modifier.padding(vertical = 8.dp))

        Button(
            onClick = viewModel::imprimirPrueba,
            enabled = estado.config.lista && !estado.imprimiendoPrueba,
            modifier = Modifier.fillMaxWidth(),
        ) {
            if (estado.imprimiendoPrueba) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Icon(Icons.Default.Print, contentDescription = null)
            }
            Spacer(Modifier.width(8.dp))
            Text("Imprimir etiqueta de prueba")
        }
    }
}

@Composable
private fun FilaOpcion(
    texto: String,
    detalle: String?,
    seleccionado: Boolean,
    onClick: () -> Unit,
    icono: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = seleccionado, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = seleccionado, onClick = null)
        Spacer(Modifier.width(12.dp))
        if (icono != null) {
            icono()
            Spacer(Modifier.width(8.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(texto, style = MaterialTheme.typography.bodyLarge)
            if (detalle != null) {
                Text(detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
