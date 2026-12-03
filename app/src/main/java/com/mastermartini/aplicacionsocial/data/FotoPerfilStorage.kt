package com.mastermartini.aplicacionsocial.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

// Guarda la foto de perfil en el almacenamiento interno, una por usuario
class FotoPerfilStorage(private val context: Context) {

    private fun archivo(userId: Long) = File(context.filesDir, "foto_perfil_$userId.jpg")

    suspend fun guardar(userId: Long, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        try {
            val entrada = context.contentResolver.openInputStream(uri) ?: return@withContext false
            entrada.use { input -> archivo(userId).outputStream().use { input.copyTo(it) } }
            true
        } catch (e: IOException) {
            false
        } catch (e: SecurityException) {
            false
        }
    }

    suspend fun cargar(userId: Long): Bitmap? = withContext(Dispatchers.IO) {
        val f = archivo(userId)
        if (!f.exists()) return@withContext null
        // Reduce el tamaño al decodificar para no cargar una foto de 12 MP completa
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, limites)
        var muestra = 1
        while (limites.outWidth / muestra > 1024 || limites.outHeight / muestra > 1024) muestra *= 2
        BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = muestra })
    }
}