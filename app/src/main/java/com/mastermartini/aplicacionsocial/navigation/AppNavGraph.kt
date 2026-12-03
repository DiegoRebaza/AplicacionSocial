package com.mastermartini.aplicacionsocial.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.mastermartini.aplicacionsocial.ui.view.*
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

private val cursoIdArgument = listOf(
    navArgument(Rutas.ARG_CURSO_ID) { type = NavType.IntType }
)

private fun NavBackStackEntry.cursoId(): Int =
    arguments?.getInt(Rutas.ARG_CURSO_ID) ?: 0

@Composable
fun AppNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Rutas.SPLASH,
        modifier = modifier,
        enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 6 } },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 6 } }
    ) {
        composable(Rutas.SPLASH) { SplashScreen(navController) }
        composable(Rutas.LOGIN) { LoginScreen(navController, authViewModel) }
        composable(Rutas.REGISTER) { RegisterScreen(navController, authViewModel) }
        composable(Rutas.DASHBOARD) { DashboardScreen(navController, authViewModel) }
        composable(Rutas.UPLOAD) { SubirVideoScreen(authViewModel) }
        composable(Rutas.CONTACTO) { ContactoScreen(navController, authViewModel) }
        composable(Rutas.PERFIL) { PerfilScreen(navController, authViewModel) }
        composable(Rutas.RECUPERAR) { RecuperarScreen(navController) }
        composable(Rutas.REGISTER_EMPRESA) { RegistroEmpresaScreen(
                onRegistrar = { /* pendiente: conectar con el ViewModel */ },
                onVolver = { navController.popBackStack() }
            )
        }
        composable(Rutas.ADMIN) {
            if (authViewModel.puedeModerar) AdminScreen(authViewModel)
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