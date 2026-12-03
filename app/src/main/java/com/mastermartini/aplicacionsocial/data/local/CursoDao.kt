package com.mastermartini.aplicacionsocial.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

@Dao
abstract class CursoDao {

    @Query("SELECT * FROM cursos ORDER BY id")
    abstract suspend fun obtenerTodos(): List<CursoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarTodos(cursos: List<CursoEntity>)

    @Query("DELETE FROM cursos")
    abstract suspend fun borrarTodos()

    // Borrar e insertar en una sola transacción: el caché nunca queda a medias
    @Transaction
    open suspend fun reemplazar(cursos: List<CursoEntity>) {
        borrarTodos()
        insertarTodos(cursos)
    }
}