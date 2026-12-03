package com.mastermartini.aplicacionsocial.ui.view

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.mastermartini.aplicacionsocial.ui.theme.GoldMartini
import com.mastermartini.aplicacionsocial.ui.theme.TextPrimary
import com.mastermartini.aplicacionsocial.viewModel.AuthViewModel

// Datos FICTICIOS para el MVP
private const val TELEFONO = "+56912345678"
private const val WHATSAPP = "56912345678"
private const val CORREO = "contacto@mastermartini-demo.cl"

private fun abrir(context: Context, intent: Intent) {
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, "No se encontró una app para esta acción", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun ContactoScreen(navController: NavController, viewModel: AuthViewModel) {
    val context = LocalContext.current
    var nombre by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Contáctanos", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(8.dp))
        Text("Escríbenos o llámanos, estamos para ayudarte.", style = MaterialTheme.typography.bodyLarge)

        Spacer(Modifier.height(24.dp))

        // --- Contacto directo ---
        Button(
            onClick = {
                abrir(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://wa.me/$WHATSAPP")))
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.Send, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Escribir por WhatsApp")
        }

        Spacer(Modifier.height(12.dp))

        Button(
            onClick = {
                abrir(context, Intent(Intent.ACTION_DIAL, Uri.parse("tel:$TELEFONO")))
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GoldMartini,
                contentColor = TextPrimary
            )
        ) {
            Icon(Icons.Filled.Call, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Llamar: $TELEFONO")
        }

        Spacer(Modifier.height(32.dp))

        // --- Formulario ---
        Text("O déjanos un mensaje", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = mensaje,
            onValueChange = { mensaje = it },
            label = { Text("Tu mensaje") },
            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
            maxLines = 6
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                if (nombre.isBlank() || mensaje.isBlank()) {
                    feedback = "Completa tu nombre y tu mensaje."
                } else {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:")
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(CORREO))
                        putExtra(Intent.EXTRA_SUBJECT, "Consulta desde la app - $nombre")
                        putExtra(Intent.EXTRA_TEXT, mensaje)
                    }
                    abrir(context, intent)
                    feedback = "Revisa tu app de correo para enviar el mensaje."
                    mensaje = ""
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp)
        ) {
            Icon(Icons.Filled.Email, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Enviar mensaje")
        }

        if (feedback.isNotEmpty()) {
            Text(feedback, modifier = Modifier.padding(top = 12.dp), color = MaterialTheme.colorScheme.primary)
        }
    }
}