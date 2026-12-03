package com.mastermartini.aplicacionsocial.ui.view

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.navigation.Rutas
import com.mastermartini.aplicacionsocial.ui.components.AuthTextField
import com.mastermartini.aplicacionsocial.viewModel.PasoRecuperacion
import com.mastermartini.aplicacionsocial.viewModel.RecuperarViewModel

@Composable
fun RecuperarScreen(
    navController: NavController,
    viewModel: RecuperarViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.recuperar_titulo),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Transición animada entre los 3 pasos
        AnimatedContent(targetState = estado.paso, label = "pasoRecuperacion") { paso ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                when (paso) {
                    PasoRecuperacion.EMAIL -> {
                        Text(stringResource(R.string.recuperar_paso_email))
                        Spacer(modifier = Modifier.height(16.dp))
                        AuthTextField(
                            value = estado.email,
                            onValueChange = viewModel::onEmail,
                            label = stringResource(R.string.campo_email),
                            error = estado.emailError
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        BotonPrincipal(
                            texto = stringResource(R.string.recuperar_enviar),
                            cargando = estado.cargando,
                            onClick = viewModel::enviarCodigo
                        )
                    }

                    PasoRecuperacion.CODIGO -> {
                        estado.codigoDemo?.let {
                            Text(
                                stringResource(R.string.recuperar_codigo_demo, it),
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        AuthTextField(
                            value = estado.codigo,
                            onValueChange = viewModel::onCodigo,
                            label = stringResource(R.string.campo_codigo),
                            error = estado.codigoError
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        AuthTextField(
                            value = estado.nuevaPassword,
                            onValueChange = viewModel::onPassword,
                            label = stringResource(R.string.campo_password_nueva),
                            error = estado.passwordError,
                            visualTransformation = PasswordVisualTransformation()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        BotonPrincipal(
                            texto = stringResource(R.string.recuperar_confirmar),
                            cargando = estado.cargando,
                            onClick = viewModel::confirmar
                        )
                    }

                    PasoRecuperacion.LISTO -> {
                        Text(
                            stringResource(R.string.recuperar_exito),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        estado.mensajeError?.let {
            Text(it, modifier = Modifier.padding(top = 12.dp), color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = {
            navController.navigate(Rutas.LOGIN) { popUpTo(Rutas.LOGIN) { inclusive = true } }
        }) {
            Text(stringResource(R.string.volver_login), color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun BotonPrincipal(texto: String, cargando: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = !cargando,
        modifier = Modifier.fillMaxWidth().height(50.dp)
    ) {
        if (cargando) CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
        else Text(texto)
    }
}