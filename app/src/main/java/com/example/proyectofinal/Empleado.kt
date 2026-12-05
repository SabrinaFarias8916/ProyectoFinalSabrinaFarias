package com.example.proyectofinal
import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity (tableName="EMPLEADOS")
data class Empleado(
    @PrimaryKey(autoGenerate = true)
    val id: Int=0,
    val nombre: String,
    val valorHora: Int
)