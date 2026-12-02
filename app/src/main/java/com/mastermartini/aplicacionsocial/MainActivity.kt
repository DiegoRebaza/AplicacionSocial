package com.mastermartini.aplicacionsocial

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.ui.theme.AplicacionSocialTheme
import ccom.mastermartini.aplicacionsocial.viewModel.AuthViewModel
import com.mastermartini.aplicacionsocial.view.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val authViewModel: AuthViewModel = viewModel()
            // Se corrigió el nombre del tema para que coincida con el import AplicacionSocialTheme
            AplicacionSocialTheme(darkTheme = authViewModel.isDarkMode) {
                PlataformaMovilApp(authViewModel)
            }
        }
    }
}

private data class BottomBarItem(val route: String, val label: String, val icon: ImageVector)

private val itemInicio = BottomBarItem(Rutas.DASHBOARD, "Inicio", Icons.Filled.Home)
private val itemSubir = BottomBarItem(Rutas.UPLOAD, "Subir", Icons.Filled.AddCircle)
private val itemContacto = BottomBarItem(Rutas.CONTACTO, "Contacto", Icons.Filled.Person)
private val itemRevision = BottomBarItem(Rutas.ADMIN, "Revisión", Icons.Filled.AdminPanelSettings)
private val itemPerfil = BottomBarItem(Rutas.PERFIL, "Perfil", Icons.Filled.Person)

// El item de revisión solo aparece para el administrador
private fun itemsPara(esAdmin: Boolean) = buildList {
    add(itemInicio)
    add(itemSubir)
    add(itemContacto)
    if (esAdmin) add(itemRevision)
    add(itemPerfil)
}

@Composable
private fun PlataformaMovilApp(authViewModel: AuthViewModel) {
    val navController = rememberNavController()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route
    val items = itemsPara(authViewModel.esAdmin)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (items.any { it.route == currentRoute } || currentRoute?.startsWith("video") == true || currentRoute?.startsWith("receta") == true) {
                BottomBar(
                    items = items,
                    currentRoute = currentRoute,
                    onNavigate = { route -> navController.navigate(route) { launchSingleTop = true } },
                    onBack = { navController.popBackStack() }
                )
            }
        }
    ) { paddingValues ->
        AppNavHost(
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
            NavigationBarItem(
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label) },
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) }
            )
        }
        // BOTÓN DINÁMICO AL FINAL: Si está en video o receta muestra volver
        if (currentRoute?.startsWith("video") == true || currentRoute?.startsWith("receta") == true) {
            NavigationBarItem(
                icon = { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") },
                label = { Text("Volver") },
                selected = false,
                onClick = onBack
            )
        }
    }
}

private val cursoIdArgument = listOf(
    navArgument(Rutas.ARG_CURSO_ID) { type = NavType.IntType }
)

private fun NavBackStackEntry.cursoId(): Int =
    arguments?.getInt(Rutas.ARG_CURSO_ID) ?: 0

@Composable
private fun AppNavHost(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Rutas.LOGIN,
        modifier = modifier
    ) {
        composable(Rutas.LOGIN) { LoginScreen(navController, authViewModel) }
        composable(Rutas.REGISTER) { RegisterScreen(navController, authViewModel) }
        composable(Rutas.DASHBOARD) { DashboardScreen(navController, authViewModel) }
        composable(Rutas.UPLOAD) { SubirVideoScreen(authViewModel) }
        composable(Rutas.CONTACTO) { ContactoScreen(navController, authViewModel) }
        composable(Rutas.PERFIL) { PerfilScreen(navController, authViewModel) }
        composable(Rutas.ADMIN) {
            // Defensa extra: si no es admin no se muestra la pantalla de revisión
            if (authViewModel.esAdmin) AdminScreen(authViewModel)
        }
        composable(Rutas.VIDEO, arguments = cursoIdArgument) { entry ->
            val cursoId = entry.cursoId()
            VideoScreen(navController, cursoId, authViewModel.cursoPorId(cursoId)?.videoUri)
        }
        composable(Rutas.RECETA, arguments = cursoIdArgument) { entry ->
            RecetaScreen(navController, entry.cursoId())
        }
    }
}
