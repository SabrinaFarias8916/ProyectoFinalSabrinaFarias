package com.example.proyectofinal

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Empleado::class,
        HoraTrabajada::class,
        Vale::class,
        Pago::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppBase : RoomDatabase() {
    abstract fun empleadoDao(): EmpleadoDao
    abstract fun horaTrabajadaDao(): HoraTrabajadaDao

    abstract fun valeDao(): ValeDao

    abstract fun pagoDao(): PagoDao
}
