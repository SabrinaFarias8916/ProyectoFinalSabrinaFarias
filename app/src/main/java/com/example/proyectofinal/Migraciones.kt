package com.example.proyectofinal

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

// De la versión 1 a la 2: agrego las horas trabajadas.
val MIGRATION_1_2 = object : Migration(1, 2) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `HORAS_TRABAJADAS` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `empleadoId` INTEGER NOT NULL,
                `fecha` INTEGER NOT NULL,
                `cantidadHoras` REAL NOT NULL
            )
        """.trimIndent())
    }
}

// De la versión 2 a la 3: agrego los vales.
val MIGRATION_2_3 = object : Migration(2, 3) {

    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `VALES` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `empleadoId` INTEGER NOT NULL,
                `fecha` INTEGER NOT NULL,
                `monto` REAL NOT NULL,
                `descripcion` TEXT NOT NULL
            )
        """.trimIndent())
    }
}

// De la versión 3 a la 4: agrega el saldo de vales
// y la tabla de pagos.
val MIGRATION_3_4 = object : Migration(3, 4) {

    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL("""
            ALTER TABLE `VALES`
            ADD COLUMN `descontado` INTEGER NOT NULL DEFAULT 0
        """.trimIndent())

        db.execSQL("""
            ALTER TABLE `VALES`
            ADD COLUMN `montoPendiente` REAL NOT NULL DEFAULT 0
        """.trimIndent())

        db.execSQL("""
            UPDATE `VALES`
            SET `montoPendiente` = `monto`
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `PAGOS` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `empleadoId` INTEGER NOT NULL,
                `fechaInicio` INTEGER NOT NULL,
                `fechaFin` INTEGER NOT NULL,
                `fechaPago` INTEGER NOT NULL,
                `totalHoras` REAL NOT NULL,
                `sueldoBruto` REAL NOT NULL,
                `valesDescontados` REAL NOT NULL,
                `netoPagado` REAL NOT NULL
            )
        """.trimIndent())
    }
}
