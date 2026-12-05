package com.example.proyectofinal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update

@Dao
interface HoraTrabajadaDao {
    @Insert
    suspend fun insertarHora(horaTrabajada: HoraTrabajada)
    @Query("""
        SELECT * FROM HORAS_TRABAJADAS
        WHERE empleadoId = :empleadoId
        ORDER BY fecha ASC
    """)
    suspend fun obtenerHorasEmpleado
                (empleadoId: Int ): List<HoraTrabajada>

    @Query("""
        SELECT * FROM HORAS_TRABAJADAS
        WHERE empleadoId = :empleadoId
        AND fecha BETWEEN :fechaInicio AND :fechaFin
        ORDER BY fecha ASC
    """)
    suspend fun obtenerHorasPorPeriodo(
        empleadoId: Int,
        fechaInicio: Long,
        fechaFin: Long
    ): List<HoraTrabajada>
    @Query("SELECT * FROM HORAS_TRABAJADAS")
    suspend fun obtenerTodasLasHoras(): List<HoraTrabajada>
    @Update
    suspend fun actualizarHora(hora: HoraTrabajada)

    @Query("""
    SELECT COUNT(*) FROM HORAS_TRABAJADAS
    WHERE empleadoId = :empleadoId
    AND fecha = :fecha
    AND id != :horaIdExcluir """)
    suspend fun contarHorasDelDia(
        empleadoId: Int,
        fecha: Long,
        horaIdExcluir: Int = 0
    ): Int
}
