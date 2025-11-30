package com.example.randomizadorprendas.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface PrendaDao {

    // READ: obtener todas las prendas
    @Query("SELECT * FROM prendas")
    suspend fun getAllPrendas(): List<PrendaEntity>

    // CREATE: insertar una prenda
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrenda(prenda: PrendaEntity)

    // CREATE masivo (lo usas en el randomizador)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(prendas: List<PrendaEntity>)

    // DELETE TODO (lo usas en el randomizador)
    @Query("DELETE FROM prendas")
    suspend fun deleteAll()

    // DELETE: borrar una prenda específica
    @Query("DELETE FROM prendas WHERE id = :id")
    suspend fun deleteById(id: String)

    // UPDATE: actualizar una prenda
    @Update
    suspend fun updatePrenda(prenda: PrendaEntity)
}
