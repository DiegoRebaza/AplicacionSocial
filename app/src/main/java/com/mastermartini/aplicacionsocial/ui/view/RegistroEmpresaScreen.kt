package com.mastermartini.aplicacionsocial.ui.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.mastermartini.aplicacionsocial.R
import com.mastermartini.aplicacionsocial.data.remote.RegistroEmpresaRequest
import com.mastermartini.aplicacionsocial.util.ValidadorRut
import com.mastermartini.aplicacionsocial.util.Validadores

private val TIPOS_NEGOCIO = listOf(
    "PANADERIA_PASTELERIA" to R.string.negocio_panaderia,
    "GELATERIA" to R.string.negocio_gelateria,
    "FOOD_SERVICE" to R.string.negocio_food_service,
    "RETAIL" to R.string.negocio_retail
)

@Composable
fun RegistroEmpresaScreen(
    onRegistrar: (RegistroEmpresaRequest) -> Unit,
    onVolver: () -> Unit,
    cargando: Boolean = false,
    mensaje: String? = null
) {
    var rut by rememberSaveable { mutableStateOf("") }
    var razonSocial by rememberSaveable { mutableStateOf("") }
    var nombreFantasia by rememberSaveable { mutableStateOf("") }
    var giro by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var comuna by rememberSaveable { mutableStateOf("") }
    var ciudad by rememberSaveable { mutableStateOf("") }
    var region by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var tipoNegocio by rememberSaveable { mutableStateOf("") }
    var nombre by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var intentado by rememberSaveable { mutableStateOf(false) }

    // Los errores se muestran recién después de pulsar el botón
    fun obligatorio(valor: String): Int? =
        if (valor.isBlank()) R.string.err_obligatorio else null

    val errorRut = if (ValidadorRut.esValido(rut)) null else R.string.err_rut
    val errorTelefono =
        if (telefono.count { it.isDigit() } >= 8) null else R.string.err_telefono
    val errorEmail = Validadores.email(email.trim())
    val errorPassword = Validadores.password(password)
    val errorNombre = Validadores.nombre(nombre)

    val formularioValido =
        listOf(errorRut, errorTelefono, errorEmail, errorPassword, errorNombre).all { it == null } &&
                listOf(razonSocial, giro, direccion, comuna, ciudad, region, tipoNegocio)
                    .none { it.isBlank() }

    fun visible(error: Int?): Int? = if (intentado) error else null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            stringResource(R.string.empresa_registro_titulo),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(16.dp))

        Seccion(R.string.empresa_seccion_datos)
        Campo(rut, { rut = it }, R.string.empresa_rut, visible(errorRut))
        Campo(razonSocial, { razonSocial = it }, R.string.empresa_razon_social, visible(obligatorio(razonSocial)))
        Campo(nombreFantasia, { nombreFantasia = it }, R.string.empresa_nombre_fantasia)
        Campo(giro, { giro = it }, R.string.empresa_giro, visible(obligatorio(giro)))

        Seccion(R.string.empresa_seccion_ubicacion)
        Campo(direccion, { direccion = it }, R.string.empresa_direccion, visible(obligatorio(direccion)))
        Campo(comuna, { comuna = it }, R.string.empresa_comuna, visible(obligatorio(comuna)))
        Campo(ciudad, { ciudad = it }, R.string.empresa_ciudad, visible(obligatorio(ciudad)))
        Campo(region, { region = it }, R.string.empresa_region, visible(obligatorio(region)))
        Campo(telefono, { telefono = it }, R.string.empresa_telefono, visible(errorTelefono), KeyboardType.Phone)

        Seccion(R.string.empresa_seccion_rubro)
        TIPOS_NEGOCIO.forEach { (codigo, etiqueta) ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(selected = tipoNegocio == codigo, onClick = { tipoNegocio = codigo }),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = tipoNegocio == codigo, onClick = { tipoNegocio = codigo })
                Text(stringResource(etiqueta))
            }
        }
        if (intentado && tipoNegocio.isBlank()) {
            Text(stringResource(R.string.err_obligatorio), color = MaterialTheme.colorScheme.error)
        }

        Seccion(R.string.empresa_seccion_cuenta)
        Campo(nombre, { nombre = it }, R.string.campo_nombre_completo, visible(errorNombre))
        Campo(email, { email = it }, R.string.campo_email, visible(errorEmail), KeyboardType.Email)
        Campo(
            password, { password = it }, R.string.campo_password_min, visible(errorPassword),
            KeyboardType.Password, PasswordVisualTransformation()
        )

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = {
                intentado = true
                if (formularioValido) {
                    onRegistrar(
                        RegistroEmpresaRequest(
                            nombre = nombre.trim(),
                            email = email.trim(),
                            password = password,
                            rut = ValidadorRut.normalizar(rut),
                            razonSocial = razonSocial.trim(),
                            nombreFantasia = nombreFantasia.trim().ifBlank { null },
                            giro = giro.trim(),
                            direccion = direccion.trim(),
                            comuna = comuna.trim(),
                            ciudad = ciudad.trim(),
                            region = region.trim(),
                            telefono = telefono.trim(),
                            tipoNegocio = tipoNegocio
                        )
                    )
                }
            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(stringResource(R.string.registro_boton))
        }

        mensaje?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 10.dp))
        }

        TextButton(onClick = onVolver) {
            Text(stringResource(R.string.empresa_volver), color = MaterialTheme.colorScheme.secondary)
        }
    }
}

@Composable
private fun Seccion(@StringRes titulo: Int) {
    Text(
        stringResource(titulo),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.secondary,
        modifier = Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 4.dp)
    )
}

@Composable
private fun Campo(
    valor: String,
    onCambio: (String) -> Unit,
    @StringRes etiqueta: Int,
    @StringRes error: Int? = null,
    teclado: KeyboardType = KeyboardType.Text,
    transformacion: VisualTransformation = VisualTransformation.None
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(stringResource(etiqueta)) },
        isError = error != null,
        supportingText = error?.let { id -> { Text(stringResource(id)) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = teclado),
        visualTransformation = transformacion,
        modifier = Modifier.fillMaxWidth()
    )
}