package com.example.randomizadorprendas.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prendas")
data class PrendaEntity (
    @PrimaryKey val id: String,
    val nombre: String,
    val tipo: String,
    val descripcion: String?,
    val imagen: String?
)