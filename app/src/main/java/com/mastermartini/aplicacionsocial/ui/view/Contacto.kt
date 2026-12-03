package com.mastermartini.aplicacionsocial.ui.view

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.ui.theme.GoldMartini
import com.mastermartini.aplicacionsocial.ui.theme.TextPrimary
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

// Datos FICTICIOS para el MVP
private const val TELEFONO = "+56226611700"
private const val WHATSAPP = "+56226611700"
private const val CORREO = "clientes@mastermartini.cl"

private fun abrir(context: Context, intent: Intent, sinApp: String) {
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, sinApp, Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun ContactoScreen(navController: NavController, viewModel: AuthViewModel) {
    val context = LocalContext.current
    val sinApp = stringResource(R.string.contacto_sin_app)
    val asuntoBase = stringResource(R.string.contacto_asunto)

    var nombre by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    @StringRes var feedback by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.contacto_titulo),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(8.dp))
        Text(stringResource(R.string.contacto_subtitulo), style = MaterialTheme.typography.bodyLarge)

        Spacer(Modifier.height(24.dp))

        // --- Contacto directo ---
        Button(
            onClick = {
                abrir(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$WHATSAPP")), sinApp)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.Send, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.contacto_whatsapp))
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                abrir(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$TELEFONO")), sinApp)
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldMartini,
                contentColor = TextPrimary
            )
        ) {
            Icon(Icons.Filled.Call, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.contacto_llamar, TELEFONO))
        }

        Spacer(Modifier.height(32.dp))

        // --- Formulario ---
        Text(
            stringResource(R.string.contacto_formulario_titulo),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text(stringResource(R.string.campo_nombre)) },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = mensaje,
            onValueChange = { mensaje = it },
            label = { Text(stringResource(R.string.contacto_campo_mensaje)) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
            maxLines = 6
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (nombre.isBlank() || mensaje.isBlank()) {
                    feedback = R.string.contacto_error_campos
                } else {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(CORREO))
                        putExtra(Intent.EXTRA_SUBJECT, "$asuntoBase - $nombre")
                        putExtra(Intent.EXTRA_TEXT, mensaje)
                    }
                    abrir(context, intent, sinApp)
                    feedback = R.string.contacto_revisa_correo
                    mensaje = ""
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.Email, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.contacto_enviar))
        }

        feedback?.let {
            Text(
                stringResource(it),
                modifier = Modifier.padding(top = 12.dp),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}