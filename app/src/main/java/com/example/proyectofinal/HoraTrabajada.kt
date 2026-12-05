package com.example.proyectofinal

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "HORAS_TRABAJADAS")
data class HoraTrabajada(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val empleadoId: Int,
    val fecha: Long,
    val cantidadHoras: Double
)