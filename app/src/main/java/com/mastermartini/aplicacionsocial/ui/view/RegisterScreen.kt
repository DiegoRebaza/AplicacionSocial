package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.ui.components.AuthTextField
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun RegisterScreen(navController: NavController, viewModel: AuthViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Crear Cuenta", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)

        Spacer(modifier = Modifier.height(24.dp))

        AuthTextField(
            value = viewModel.nombre,
            onValueChange = viewModel::onNombreChange,
            label = "Nombre Completo o Empresa"
        )

        Spacer(modifier = Modifier.height(8.dp))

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
            label = "Contraseña (Min 6 caracteres)",
            error = viewModel.passwordError,
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (viewModel.registrar()) {
                    navController.navigate(Rutas.LOGIN) { popUpTo(Rutas.REGISTER) { inclusive = true } }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text("Registrarse")
        }

        Text(viewModel.mensajeGlobal, modifier = Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.error)

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { navController.popBackStack() }) {
            Text("Volver al Login", color = MaterialTheme.colorScheme.secondary)
        }
    }
}
