package com.mastermartini.aplicacionsocial.data.repository

import com.mastermartini.aplicacionsocial.data.remote.LoginRequest
import com.mastermartini.aplicacionsocial.data.remote.RegisterRequest
import com.mastermartini.aplicacionsocial.data.remote.Resultado
import com.mastermartini.aplicacionsocial.data.remote.RetrofitClient
import com.mastermartini.aplicacionsocial.data.remote.UsuariosApi
import com.mastermartini.aplicacionsocial.data.remote.aModelo
import com.mastermartini.aplicacionsocial.data.remote.llamar
import com.mastermartini.aplicacionsocial.data.remote.mapear
import com.mastermartini.aplicacionsocial.model.Usuario
import com.mastermartini.aplicacionsocial.data.remote.ConfirmarRecuperacionRequest
import com.mastermartini.aplicacionsocial.data.remote.RecuperarRequest
import com.mastermartini.aplicacionsocial.data.remote.RegistroEmpresaRequest
import com.mastermartini.aplicacionsocial.data.remote.UpdateRequest

class UsuarioRepository(
    private val api: UsuariosApi = RetrofitClient.usuariosApi
) {
    suspend fun login(email: String, password: String): Resultado<Usuario> =
        llamar { api.login(LoginRequest(email, password)) }.mapear { it.aModelo() }

    suspend fun registrar(nombre: String, email: String, password: String): Resultado<Usuario> =
        llamar { api.register(RegisterRequest(nombre, email, password)) }.mapear { it.aModelo() }

    suspend fun registrarEmpresa(datos: RegistroEmpresaRequest): Resultado<Usuario> =
        llamar { api.registrarEmpresa(datos) }.mapear { it.aModelo() }
    suspend fun solicitarRecuperacion(email: String): Resultado<Map<String, String>> =
        llamar { api.recuperar(RecuperarRequest(email)) }

    suspend fun confirmarRecuperacion(
        email: String,
        codigo: String,
        nuevaPassword: String
    ): Resultado<Map<String, String>> =
        llamar { api.confirmarRecuperacion(ConfirmarRecuperacionRequest(email, codigo, nuevaPassword)) }

    suspend fun actualizar(id: Long, nombre: String, password: String?): Resultado<Usuario> =
        llamar { api.actualizar(id, UpdateRequest(nombre, password)) }.mapear { it.aModelo() }
}