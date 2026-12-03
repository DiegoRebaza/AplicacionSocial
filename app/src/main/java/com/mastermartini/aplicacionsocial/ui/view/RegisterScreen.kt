package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.ui.components.AuthTextField
import com.mastermartini.aplicacionsocial.ui.components.texto
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun RegisterScreen(navController: NavController, viewModel: AuthViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.registro_titulo),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        AuthTextField(
            value = viewModel.nombre,
            onValueChange = viewModel::onNombreChange,
            label = stringResource(R.string.campo_nombre_completo),
            error = viewModel.nombreError
        )

        Spacer(modifier = Modifier.height(8.dp))

        AuthTextField(
            value = viewModel.email,
            onValueChange = viewModel::onEmailChange,
            label = stringResource(R.string.campo_email),
            error = viewModel.emailError
        )

        Spacer(modifier = Modifier.height(8.dp))

        AuthTextField(
            value = viewModel.password,
            onValueChange = viewModel::onPasswordChange,
            label = stringResource(R.string.campo_password_min),
            error = viewModel.passwordError,
            visualTransformation = PasswordVisualTransformation()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.registrar {
                    navController.navigate(Rutas.LOGIN) { popUpTo(Rutas.REGISTER) { inclusive = true } }
                }
            },
            enabled = !viewModel.cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            if (viewModel.cargando) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.registro_boton))
            }
        }

        viewModel.mensajeGlobal?.let {
            Text(
                it.texto(),
                modifier = Modifier.padding(top = 10.dp),
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = { navController.navigate(Rutas.REGISTER_EMPRESA) }) {
            Text(stringResource(R.string.registro_soy_empresa))
        }
        Spacer(modifier = Modifier.height(16.dp))
        TextButton(onClick = { navController.popBackStack() }) {
            Text(stringResource(R.string.volver_login), color = MaterialTheme.colorScheme.secondary)
        }
    }
}