package com.mastermartini.aplicacionsocial

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mastermartini.aplicacionsocial.navigation.AppNavGraph
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.ui.theme.AplicacionSocialTheme
import com.mastermartini.aplicacionsocial.util.IdiomaManager
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(IdiomaManager.aplicar(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val authViewModel: AuthViewModel = viewModel()
            AplicacionSocialTheme(darkTheme = authViewModel.isDarkMode) {
                PlataformaMovilApp(authViewModel)
            }
        }
    }
}

private data class BottomBarItem(
    val route: String,
    @StringRes val label: Int,
    val icon: ImageVector
)

private val itemInicio = BottomBarItem(Rutas.DASHBOARD, R.string.nav_inicio, Icons.Filled.Home)
private val itemSubir = BottomBarItem(Rutas.UPLOAD, R.string.nav_subir, Icons.Filled.AddCircle)
private val itemContacto = BottomBarItem(Rutas.CONTACTO, R.string.nav_contacto, Icons.Filled.Person)
private val itemRevision = BottomBarItem(Rutas.ADMIN, R.string.nav_revision, Icons.Filled.AdminPanelSettings)
private val itemPerfil = BottomBarItem(Rutas.PERFIL, R.string.nav_perfil, Icons.Filled.Person)

// El item de revisión solo aparece para administrador y moderador
private fun itemsPara(puedeModerar: Boolean) = buildList {
    add(itemInicio)
    add(itemSubir)
    add(itemContacto)
    if (puedeModerar) add(itemRevision)
    add(itemPerfil)
}

@Composable
private fun PlataformaMovilApp(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val items = itemsPara(authViewModel.puedeModerar)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (items.any { it.route == currentRoute } ||
                currentRoute?.startsWith("video") == true ||
                currentRoute?.startsWith("receta") == true
            ) {
                BottomBar(
                    items = items,
                    currentRoute = currentRoute,
                    onNavigate = { route -> navController.navigate(route) { launchSingleTop = true } },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    ) { paddingValues ->
        AppNavGraph(
            navController = navController,
            authViewModel = authViewModel,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
private fun BottomBar(
    items: List<BottomBarItem>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onBack: () -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        items.forEach { item ->
            val etiqueta = stringResource(item.label)
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = etiqueta) },
                label = { Text(etiqueta) },
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) }
            )
        }
        // Botón dinámico: en video o receta muestra "Volver"
        if (currentRoute?.startsWith("video") == true || currentRoute?.startsWith("receta") == true) {
            val volver = stringResource(R.string.nav_volver)
            NavigationBarItem(
                icon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = volver) },
                label = { Text(volver) },
                selected = false,
                onClick = onBack
            )
        }
    }
}