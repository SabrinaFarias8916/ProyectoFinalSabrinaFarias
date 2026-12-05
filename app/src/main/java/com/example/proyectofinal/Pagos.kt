
package com.example.proyectofinal

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "PAGOS")
data class Pago(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val empleadoId: Int,
    val fechaInicio: Long,
    val fechaFin: Long,
    val fechaPago: Long,
    val totalHoras: Double,
    val sueldoBruto: Double,
    val valesDescontados: Double,
    val netoPagado: Double
)
