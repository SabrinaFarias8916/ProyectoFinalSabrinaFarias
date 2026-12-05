package com.example.proyectofinal

import java.util.Calendar

data class PeriodoPago(
    val fechaInicio: Long,
    val fechaFin: Long,
    val fechaPago: Long,
    val numeroViernes: Int,
    val esSemanaExtra: Boolean
)

object CalendarioPagos {

    // Busca los pagos del mes:segundo, cuarto y quinto viernes, si existe.
    fun obtenerPeriodosPago(
        mes: Int,
        anio: Int
    ): List<PeriodoPago> {

        require(mes in 1..12)

        // Buscamos el último viernes de pago del mes anterior.
        val calendarioMesAnterior = Calendar.getInstance().apply {
            clear()
            set(anio, mes - 1, 1)
            add(Calendar.MONTH, -1)
        }

        val mesAnterior =
            calendarioMesAnterior.get(Calendar.MONTH) + 1

        val anioAnterior =
            calendarioMesAnterior.get(Calendar.YEAR)

        val pagosAnteriores = obtenerFechasPago(
            mesAnterior,
            anioAnterior
        )

        var fechaPagoAnterior = pagosAnteriores.last().first

        // Obtenemos los viernes de pago del mes solicitado.
        val fechasPago = obtenerFechasPago(mes, anio)

        val periodos = mutableListOf<PeriodoPago>()

        for ((fechaPago, numeroViernes) in fechasPago) {

            // El período comienza el sábado posterior al pago anterior.
            val inicio = Calendar.getInstance().apply {
                timeInMillis = fechaPagoAnterior
                add(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            // El período termina el viernes de pago.
            val fin = Calendar.getInstance().apply {
                timeInMillis = fechaPago
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }

            periodos.add(
                PeriodoPago(
                    fechaInicio = inicio.timeInMillis,
                    fechaFin = fin.timeInMillis,
                    fechaPago = fechaPago,
                    numeroViernes = numeroViernes,
                    esSemanaExtra = numeroViernes == 5
                )
            )

            // El siguiente período comienza después de este pago.
            fechaPagoAnterior = fechaPago
        }

        return periodos
    }

    // Busca los viernes del mes.
    private fun obtenerFechasPago(
        mes: Int,
        anio: Int
    ): List<Pair<Long, Int>> {

        val calendario = Calendar.getInstance().apply {
            clear()
            set(anio, mes - 1, 1)
        }

        val cantidadDias = calendario.getActualMaximum(
            Calendar.DAY_OF_MONTH
        )

        val fechas = mutableListOf<Pair<Long, Int>>()
        var numeroViernes = 0

        for (dia in 1..cantidadDias) {

            calendario.set(Calendar.DAY_OF_MONTH, dia)

            if (calendario.get(Calendar.DAY_OF_WEEK) ==
                Calendar.FRIDAY
            ) {
                numeroViernes++

                if (numeroViernes == 2 ||
                    numeroViernes == 4 ||
                    numeroViernes == 5
                ) {
                    val fecha = Calendar.getInstance().apply {
                        clear()
                        set(anio, mes - 1, dia, 0, 0, 0)
                        set(Calendar.MILLISECOND, 0)
                    }

                    fechas.add(
                        Pair(fecha.timeInMillis, numeroViernes)
                    )
                }
            }
        }

        return fechas
    }
}
