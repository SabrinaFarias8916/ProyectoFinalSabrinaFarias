package com.example.proyectofinal

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "VALES")
data class Vale(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val empleadoId: Int,
    val fecha: Long,
    val monto: Double,
    val descripcion: String,

    @ColumnInfo(defaultValue = "0")
    val descontado: Boolean = false,

    @ColumnInfo(defaultValue = "0")
    val montoPendiente: Double = 0.0
)
