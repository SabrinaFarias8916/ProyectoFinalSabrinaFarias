package com.example.proyectofinal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface PagoDao {

    @Insert
    suspend fun insertarPago(pago: Pago)

    @Query("""
        SELECT * FROM PAGOS
        WHERE empleadoId = :empleadoId
        AND fechaInicio = :fechaInicio
        AND fechaFin = :fechaFin
        LIMIT 1
    """)
    suspend fun buscarPagoDelPeriodo(
        empleadoId: Int,
        fechaInicio: Long,
        fechaFin: Long
    ): Pago?

    @Query("""
        SELECT * FROM PAGOS
        WHERE fechaPago BETWEEN :inicioMes AND :finMes
        ORDER BY fechaPago ASC
    """)
    suspend fun obtenerPagosDelMes(
        inicioMes: Long,
        finMes: Long
    ): List<Pago>

    @Query("SELECT * FROM PAGOS")
    suspend fun obtenerTodosLosPagos(): List<Pago>
}
