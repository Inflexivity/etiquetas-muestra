package com.mascrap.etiquetas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.NewLabel
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mascrap.etiquetas.ui.configuracion.ConfiguracionScreen
import com.mascrap.etiquetas.ui.historial.HistorialScreen
import com.mascrap.etiquetas.ui.nueva.NuevaEtiquetaScreen
import com.mascrap.etiquetas.ui.theme.EtiquetasTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EtiquetasTheme { AppEtiquetas() }
        }
    }
}

private enum class Seccion(val ruta: String, val titulo: String, val icono: ImageVector) {
    NUEVA("nueva", "Nueva", Icons.Default.NewLabel),
    HISTORIAL("historial", "Historial", Icons.AutoMirrored.Filled.List),
    CONFIGURACION("configuracion", "Configuración", Icons.Default.Settings),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppEtiquetas() {
    val navController = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val seccionActual = Seccion.entries.firstOrNull { it.ruta == rutaActual } ?: Seccion.NUEVA

    fun ir(seccion: Seccion) {
        navController.navigate(seccion.ruta) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(if (seccionActual == Seccion.NUEVA) "Nueva etiqueta" else seccionActual.titulo)
            })
        },
        bottomBar = {
            NavigationBar {
                Seccion.entries.forEach { seccion ->
                    NavigationBarItem(
                        selected = seccion == seccionActual,
                        onClick = { ir(seccion) },
                        icon = { Icon(seccion.icono, contentDescription = null) },
                        label = { Text(seccion.titulo) },
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Seccion.NUEVA.ruta,
            modifier = Modifier.padding(padding),
        ) {
            composable(Seccion.NUEVA.ruta) {
                NuevaEtiquetaScreen(snackbar, irAConfiguracion = { ir(Seccion.CONFIGURACION) })
            }
            composable(Seccion.HISTORIAL.ruta) { HistorialScreen(snackbar) }
            composable(Seccion.CONFIGURACION.ruta) { ConfiguracionScreen(snackbar) }
        }
    }
}
