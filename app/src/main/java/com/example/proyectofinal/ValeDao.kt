
package com.example.proyectofinal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ValeDao {

    @Insert
    suspend fun insertarVale(vale: Vale)

    @Query("""
        SELECT * FROM VALES
        WHERE empleadoId = :empleadoId
        ORDER BY fecha DESC
    """)
    suspend fun obtenerValesEmpleado(
        empleadoId: Int
    ): List<Vale>

    @Query("""
        SELECT * FROM VALES
        WHERE empleadoId = :empleadoId
        AND montoPendiente > 0
        ORDER BY fecha ASC, id ASC
    """)
    suspend fun obtenerValesPendientes(
        empleadoId: Int
    ): List<Vale>

    @Query("""
        UPDATE VALES
        SET montoPendiente = :nuevoSaldo,
            descontado = :descontado
        WHERE id = :valeId
    """)
    suspend fun actualizarSaldoVale(
        valeId: Int,
        nuevoSaldo: Double,
        descontado: Boolean
    )

    @Query("SELECT * FROM VALES")
    suspend fun obtenerTodosLosVales(): List<Vale>
}
