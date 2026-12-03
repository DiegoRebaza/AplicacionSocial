package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.ui.components.AuthTextField
import com.mastermartini.aplicacionsocial.ui.components.texto
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel) {
    var passwordVisible by remember { mutableStateOf(false) }
    val sesion by viewModel.sesionGuardada.collectAsState(initial = null)

    // Auto-login con la sesión guardada, salvo que el usuario acabe de cerrar sesión
    LaunchedEffect(sesion) {
        val s = sesion
        if (s != null && !viewModel.acabaDeCerrarSesion) {
            viewModel.restaurarSesion(s)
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

            Text(
                stringResource(R.string.login_bienvenida),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.secondary
            )

            Spacer(modifier = Modifier.height(16.dp))

            Image(
                painter = painterResource(id = R.drawable.logo_master_martini),
                contentDescription = stringResource(R.string.desc_logo),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .padding(bottom = 24.dp),
                contentScale = ContentScale.Fit
            )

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
                label = stringResource(R.string.campo_password),
                error = viewModel.passwordError,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val icon =
                        if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = icon,
                            contentDescription = stringResource(R.string.login_mostrar_password)
                        )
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
                Text(stringResource(R.string.login_recordarme), style = MaterialTheme.typography.bodyMedium)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { viewModel.login { navController.irAlDashboard() } },
                enabled = !viewModel.cargando,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                if (viewModel.cargando) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                } else {
                    Text(stringResource(R.string.login_ingresar))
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

            TextButton(onClick = { navController.navigate(Rutas.REGISTER) }) {
                Text(stringResource(R.string.login_registrate), color = MaterialTheme.colorScheme.secondary)
            }

            TextButton(onClick = { navController.navigate(Rutas.RECUPERAR) }) {
                Text(stringResource(R.string.login_olvide), color = MaterialTheme.colorScheme.secondary)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }

        // FOOTER (franja verde oscuro)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF004A3A))
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.footer_master_martini),
                contentDescription = stringResource(R.string.desc_footer),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(80.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}

private fun NavController.irAlDashboard() {
    navigate(Rutas.DASHBOARD) { popUpTo(Rutas.LOGIN) { inclusive = true } }
}