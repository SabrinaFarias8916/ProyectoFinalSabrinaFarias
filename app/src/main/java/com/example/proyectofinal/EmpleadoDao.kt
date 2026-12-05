package com.example.proyectofinal

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
@Dao
interface EmpleadoDao {
    @Insert
    suspend fun insertarEmpleado(empleado: Empleado)

    @Query(" SELECT * FROM EMPLEADOS ")
    suspend fun obtenerEmpleados(): List<Empleado>

    @Delete
    suspend fun eliminarEmpleado(empleado: Empleado)
    @Update
    suspend fun actualizarEmpleado(empleado: Empleado)
}