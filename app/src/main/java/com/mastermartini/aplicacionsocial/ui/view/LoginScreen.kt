package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.ui.components.AuthTextField
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel) {
    var passwordVisible by remember { mutableStateOf(false) }
    val savedEmail by viewModel.sesionGuardada.collectAsState(initial = null)

    // Auto-login con la sesión guardada, salvo que el usuario acabe de cerrar sesión
    LaunchedEffect(savedEmail) {
        val email = savedEmail
        if (!email.isNullOrEmpty() && !viewModel.acabaDeCerrarSesion) {
            viewModel.restaurarSesion(email)
            navController.irAlDashboard()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ÁREA CENTRAL SCROLLEABLE
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Text("Bienvenido a", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.secondary)

            Spacer(modifier = Modifier.height(16.dp))

            // LOGO PRINCIPAL
            Image(
                painter = painterResource(id = R.drawable.logo_master_martini),
                contentDescription = "Logo Master Martini",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(bottom = 24.dp),
                contentScale = ContentScale.Fit
            )

            AuthTextField(
                value = viewModel.email,
                onValueChange = viewModel::onEmailChange,
                label = "Correo Electrónico",
                error = viewModel.emailError
            )

            Spacer(modifier = Modifier.height(8.dp))

            AuthTextField(
                value = viewModel.password,
                onValueChange = viewModel::onPasswordChange,
                label = "Contraseña",
                error = viewModel.passwordError,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val icon =
                        if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = icon, contentDescription = "Mostrar contraseña")
                    }
                }
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = viewModel.recordarme,
                    onCheckedChange = viewModel::onRecordarmeChange
                )
                Text("Recordarme", style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { if (viewModel.login()) navController.irAlDashboard() },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Ingresar")
            }

            Text(viewModel.mensajeGlobal, modifier = Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.error)

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = { navController.navigate(Rutas.REGISTER) }) {
                Text("¿No tienes cuenta? Regístrate aquí", color = MaterialTheme.colorScheme.secondary)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // FOOTER (Franja verde oscuro)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF004A3A))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.footer_master_martini),
                contentDescription = "Footer Qualità Italiana",
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(80.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

// Extension para simplificar codigo
private fun NavController.irAlDashboard() {
    navigate(Rutas.DASHBOARD) { popUpTo(Rutas.LOGIN) { inclusive = true } }
}