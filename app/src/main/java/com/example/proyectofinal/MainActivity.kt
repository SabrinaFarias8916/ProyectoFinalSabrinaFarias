package com.example.proyectofinal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.example.proyectofinal.ui.theme.ProyectoFinalTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.min
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import java.text.NumberFormat


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ProyectoFinalTheme {
                AppControlEmpleados()
            }
        }
    }
}

@Composable
fun AppControlEmpleados() {

    val contexto = LocalContext.current

    val db = remember {
        Room.databaseBuilder(
            contexto.applicationContext,
            AppBase::class.java,
            "base_empleados"
        )
            .addMigrations(
                MIGRATION_1_2,
                MIGRATION_2_3,
                MIGRATION_3_4
            )
            .build()
    }

    val empleadoDao = db.empleadoDao()
    val horasDao = db.horaTrabajadaDao()
    val valeDao = db.valeDao()
    val pagoDao = db.pagoDao()

    val scope = rememberCoroutineScope()

    var pantalla by remember {
        mutableStateOf("INICIO")
    }

    var empleados by remember {
        mutableStateOf(emptyList<Empleado>())
    }

    var mensaje by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {
        empleados = empleadoDao.obtenerEmpleados()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text(
            "Control de Sueldos",
            style = MaterialTheme.typography.headlineMedium
        )

        if (mensaje.isNotBlank()) {
            Text(
                mensaje,
                color = MaterialTheme.colorScheme.primary
            )
        }

        when (pantalla) {

            // PANTALLA PRINCIPAL

            "INICIO" -> {

                Text(
                    "Administrá empleados, registrá sus horas y consultá las liquidaciones.",
                    style = MaterialTheme.typography.bodyLarge
                )

                BotonMenu(
                    titulo = "Empleados",
                    detalle = "Agregar empleados y actualizar su valor por hora"
                ) {
                    pantalla = "EMPLEADOS"
                    mensaje = ""
                }

                BotonMenu(
                    titulo = "Horas trabajadas",
                    detalle = "Registrar y corregir las horas de cada empleado"
                ) {
                    pantalla = "HORAS"
                    mensaje = ""
                }

                BotonMenu(
                    titulo = "Vales",
                    detalle = "Registrar adelantos y consultar sus descuentos"
                ) {
                    pantalla = "VALES"
                    mensaje = ""
                }

                BotonMenu(
                    titulo = "Liquidar pagos",
                    detalle = "Calcular y registrar los pagos de cada período"
                ) {
                    pantalla = "PAGOS"
                    mensaje = ""
                }

                BotonMenu(
                    titulo = "Resumen mensual",
                    detalle = "Consultar sueldos, pagos y vales del mes"
                ) {
                    pantalla = "RESUMEN"
                    mensaje = ""
                }
            }

            // PANTALLA DE EMPLEADOS

            "EMPLEADOS" -> {

                var nombre by remember {
                    mutableStateOf("")
                }

                var valorHora by remember {
                    mutableStateOf("")
                }
                var empleadoEnEdicion by remember {
                    mutableStateOf<Empleado?>(null)
                }
                BotonVolver {
                    pantalla = "INICIO"
                }

                Text(
                    "Empleados",
                    style = MaterialTheme.typography.titleLarge
                )

                Campo(nombre,
                    { nombre = it },
                    "Nombre"
                )

                Campo(
                    valorHora,
                    { valorHora = it },
                    "Valor por hora"
                )

                Button(onClick = {

                    val valor = valorHora.toIntOrNull()

                    if (nombre.isBlank() || valor == null || valor <= 0) {

                        mensaje = "Ingresá un nombre y un valor por hora válido."

                    } else {

                        scope.launch {

                            val empleadoActual = empleadoEnEdicion

                            if (empleadoActual == null) {

                                empleadoDao.insertarEmpleado(
                                    Empleado(
                                        nombre = nombre.trim(),
                                        valorHora = valor
                                    )
                                )

                                mensaje = "Empleado guardado."

                            } else {

                                empleadoDao.actualizarEmpleado(
                                    empleadoActual.copy(
                                        nombre = nombre.trim(),
                                        valorHora = valor
                                    )
                                )

                                mensaje = "Empleado actualizado."
                            }

                            empleados = empleadoDao.obtenerEmpleados()

                            nombre = ""
                            valorHora = ""
                            empleadoEnEdicion = null
                        }
                    }

                }) {
                    Text(
                        if (empleadoEnEdicion == null) {
                            "Guardar empleado"
                        } else {
                            "Guardar cambios"
                        })
                }

                empleados.forEach { empleado ->

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                    ) {

                        Text(
                            "${empleado.id} - ${empleado.nombre}"
                        )

                        Button(onClick = {

                            empleadoEnEdicion = empleado

                            nombre = empleado.nombre
                            valorHora = empleado.valorHora.toString()

                            mensaje = "Editando ${empleado.nombre}"

                        }) {
                            Text("Editar")
                        }
                    }
                }
            }

            // PANTALLA DE HORAS TRABAJADAS

            "HORAS" -> {

                var empleadoId by remember {
                    mutableStateOf("")
                }

                var fecha by remember {
                    mutableStateOf(fechaHoyTexto())
                }

                var cantidad by remember {
                    mutableStateOf("")
                }
                var horaEnEdicion by remember {
                    mutableStateOf<HoraTrabajada?>(null)
                }

                var listaHoras by remember {
                    mutableStateOf(emptyList<HoraTrabajada>())
                }

                LaunchedEffect(Unit) {
                    listaHoras = horasDao.obtenerTodasLasHoras()
                }
                BotonVolver {
                    pantalla = "INICIO"
                }

                Text(
                    "Registrar horas",
                    style = MaterialTheme.typography.titleLarge
                )

                ListaEmpleados(empleados)

                SelectorEmpleado(
                    empleados = empleados,
                    empleadoSeleccionadoId = empleadoId.toIntOrNull(),
                    onEmpleadoSeleccionado = { empleado ->
                        empleadoId = empleado.id.toString()
                    }
                )

                Campo(
                    fecha,
                    { fecha = it },
                    "Fecha (dd/MM/yyyy)"
                )

                Campo(
                    cantidad,
                    { cantidad = it },
                    "Cantidad de horas"
                )


                Button(onClick = {
                    val id = empleadoId.toIntOrNull()

                    val empleadoExiste = empleados.any { it.id == id }

                    val fechaMillis = convertirFecha(fecha)

                    val horas = cantidad
                        .replace(",", ".")
                        .toDoubleOrNull()

                    if (!empleadoExiste ||
                        fechaMillis == null ||
                        horas == null ||
                        horas <= 0
                    ) {
                        mensaje = "Revisá el ID, la fecha y la cantidad de horas."

                    } else {

                        scope.launch {

                            val horaActual = horaEnEdicion

                            // Verificar si ya existen horas para ese empleado y fecha
                            val cantidadRegistros = horasDao.contarHorasDelDia(
                                empleadoId = id!!,
                                fecha = fechaMillis,
                                horaIdExcluir = horaActual?.id ?: 0
                            )

                            if (cantidadRegistros > 0) {

                                mensaje = "Ya cargaste las horas de este empleado para ese día."

                            } else {

                                if (horaActual == null) {
                                    horasDao.insertarHora(
                                        HoraTrabajada(
                                            empleadoId = id,
                                            fecha = fechaMillis,
                                            cantidadHoras = horas
                                        )
                                    )

                                    mensaje = "Horas guardadas correctamente."

                                } else {
                                    horasDao.actualizarHora(
                                        horaActual.copy(
                                            empleadoId = id,
                                            fecha = fechaMillis,
                                            cantidadHoras = horas
                                        )
                                    )

                                    mensaje = "Horas actualizadas correctamente."
                                }

                                listaHoras = horasDao.obtenerTodasLasHoras()

                                empleadoId = ""
                                fecha = fechaHoyTexto()
                                cantidad = ""
                                horaEnEdicion = null
                            }
                        }
                    }

                }) {
                    Text(
                        if (horaEnEdicion == null) "Guardar horas"
                        else "Guardar cambios"
                    )
                }

                // LISTADO DE HORAS REGISTRADAS

                Text(
                    "Historial de horas trabajadas",
                    style = MaterialTheme.typography.titleLarge
                )

                if (listaHoras.isEmpty()) {

                    Text("Todavía no hay horas registradas.")

                } else {

                    listaHoras
                        .sortedByDescending { it.fecha }
                        .forEach { hora ->

                            val empleado = empleados.firstOrNull {
                                it.id == hora.empleadoId
                            }

                            Card(
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {

                                    Text(
                                        "Empleado: ${empleado?.nombre ?: "ID ${hora.empleadoId}"}",
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        "Fecha: ${formatearFecha(hora.fecha)}"
                                    )

                                    Text(
                                        "Horas trabajadas: ${hora.cantidadHoras}"
                                    )
                                }
                            }
                        }
                }

            }
                // PANTALLA DE VALES

            "VALES" -> {

                var empleadoId by remember {
                    mutableStateOf("")
                }

                var fecha by remember {
                    mutableStateOf(fechaHoyTexto())
                }

                var monto by remember {
                    mutableStateOf("")
                }

                var descripcion by remember {
                    mutableStateOf("")
                }

                BotonVolver {
                    pantalla = "INICIO"
                }

                Text(
                    "Registrar vale",
                    style = MaterialTheme.typography.titleLarge
                )

                ListaEmpleados(empleados)

                SelectorEmpleado(
                    empleados = empleados,
                    empleadoSeleccionadoId = empleadoId.toIntOrNull(),
                    onEmpleadoSeleccionado = { empleado ->
                        empleadoId = empleado.id.toString()
                    }
                )

                Campo(
                    fecha,
                    { fecha = it },
                    "Fecha (dd/MM/yyyy)"
                )

                Campo(
                    monto,
                    { monto = it },
                    "Importe del vale"
                )

                Campo(
                    descripcion,
                    { descripcion = it },
                    "Descripción"
                )

                Button(onClick = {

                    val id = empleadoId.toIntOrNull()
                    val fechaMillis = convertirFecha(fecha)

                    val importe = monto
                        .replace(",", ".")
                        .toDoubleOrNull()

                    if (empleados.none { it.id == id } ||
                        fechaMillis == null ||
                        importe == null ||
                        importe <= 0
                    ) {

                        mensaje = "Revisá el empleado, la fecha y el importe."

                    } else {

                        scope.launch {

                            valeDao.insertarVale(
                                Vale(
                                    empleadoId = id!!,
                                    fecha = fechaMillis,
                                    monto = importe,
                                    descripcion = descripcion.ifBlank {
                                        "Vale"
                                    },
                                    descontado = false,
                                    montoPendiente = importe
                                )
                            )

                            monto = ""
                            descripcion = ""

                            mensaje = "Vale guardado. Queda pendiente de descuento."
                        }
                    }

                }) {
                    Text("Guardar vale")
                }
            }

            // PANTALLA DE PAGOS

            "PAGOS" -> {

                var empleadoId by remember {
                    mutableStateOf("")
                }

                var mesTexto by remember {
                    mutableStateOf(mesActualTexto())
                }

                var anioTexto by remember {
                    mutableStateOf(anioActualTexto())
                }

                BotonVolver {
                    pantalla = "INICIO"
                }

                Text(
                    "Liquidación de pagos",
                    style = MaterialTheme.typography.titleLarge
                )

                Text("Ingresá el ID del empleado y el mes/año que querés liquidar.")

                ListaEmpleados(empleados)

                Campo(
                    empleadoId,
                    { empleadoId = it },
                    "Número de empleado (ID)"
                )

                Campo(
                    mesTexto,
                    { mesTexto = it },
                    "Mes (1 a 12)"
                )

                Campo(
                    anioTexto,
                    { anioTexto = it },
                    "Año"
                )

                val id = empleadoId.toIntOrNull()
                val mes = mesTexto.toIntOrNull()
                val anio = anioTexto.toIntOrNull()

                if (
                    id != null &&
                    mes != null &&
                    mes in 1..12 &&
                    anio != null &&
                    empleados.any { it.id == id }
                ) {

                    val periodos = remember(mes, anio) {
                        CalendarioPagos.obtenerPeriodosPago(
                            mes,
                            anio
                        )
                    }

                    periodos.forEach { periodo ->

                        val empleado = empleados.first {
                            it.id == id
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                "Pago del ${formatearFecha(periodo.fechaPago)}" +
                                        if (periodo.esSemanaExtra) {
                                            " (quinto viernes)"
                                        } else {
                                            ""
                                        }
                            )

                            Text(
                                "Período: ${formatearFecha(periodo.fechaInicio)} al " +
                                        formatearFecha(periodo.fechaFin)
                            )

                            Button(onClick = {

                                scope.launch {

                                    val existente =
                                        pagoDao.buscarPagoDelPeriodo(
                                            empleado.id,
                                            periodo.fechaInicio,
                                            periodo.fechaFin
                                        )

                                    if (existente != null) {

                                        mensaje =
                                            "Este período ya fue liquidado para ${empleado.nombre}."

                                    } else {

                                        val horas =
                                            horasDao.obtenerHorasPorPeriodo(
                                                empleado.id,
                                                periodo.fechaInicio,
                                                periodo.fechaFin
                                            )

                                        val totalHoras =
                                            horas.sumOf { it.cantidadHoras }

                                        val bruto =
                                            totalHoras * empleado.valorHora

                                        val valesPendientes =
                                            valeDao.obtenerValesPendientes(
                                                empleado.id
                                            )

                                        // Descontamos los vales pendientes
                                        // hasta cubrir el sueldo bruto.

                                        var disponibleParaDescontar = bruto
                                        var descontado = 0.0

                                        for (vale in valesPendientes) {

                                            if (disponibleParaDescontar <= 0.0) {
                                                break
                                            }

                                            val aplicar = min(
                                                vale.montoPendiente,
                                                disponibleParaDescontar
                                            )

                                            val saldoNuevo =
                                                vale.montoPendiente - aplicar

                                            valeDao.actualizarSaldoVale(
                                                valeId = vale.id,
                                                nuevoSaldo = saldoNuevo,
                                                descontado = saldoNuevo <= 0.009
                                            )

                                            descontado += aplicar

                                            disponibleParaDescontar -= aplicar
                                        }

                                        val neto = (
                                                bruto - descontado
                                                ).coerceAtLeast(0.0)

                                        pagoDao.insertarPago(
                                            Pago(
                                                empleadoId = empleado.id,
                                                fechaInicio = periodo.fechaInicio,
                                                fechaFin = periodo.fechaFin,
                                                fechaPago = periodo.fechaPago,
                                                totalHoras = totalHoras,
                                                sueldoBruto = bruto,
                                                valesDescontados = descontado,
                                                netoPagado = neto
                                            )
                                        )

                                        mensaje =
                                            "Pago registrado para ${empleado.nombre}. " +
                                                    "Horas: ${"%.2f".format(totalHoras)}. " +
                                                    "Neto: ${formatearImporte(neto)}."
                                    }
                                }

                            }) {
                                Text("Liquidar y registrar pago")
                            }
                        }
                    }

                } else {

                    Text(
                        "Completá un ID válido y un mes/año correctos para ver los viernes de pago."
                    )
                }
            }

            // PANTALLA DE RESUMEN MENSUAL

            "RESUMEN" -> {

                var mesTexto by remember {
                    mutableStateOf(mesActualTexto())
                }

                var anioTexto by remember {
                    mutableStateOf(anioActualTexto())
                }

                var resultado by remember {
                    mutableStateOf("")
                }

                BotonVolver {
                    pantalla = "INICIO"
                }

                Text(
                    "Resumen mensual",
                    style = MaterialTheme.typography.titleLarge
                )

                Campo(
                    mesTexto,
                    { mesTexto = it },
                    "Mes (1 a 12)"
                )

                Campo(
                    anioTexto,
                    { anioTexto = it },
                    "Año"
                )

                Button(onClick = {

                    val mes = mesTexto.toIntOrNull()
                    val anio = anioTexto.toIntOrNull()

                    if (
                        mes == null ||
                        mes !in 1..12 ||
                        anio == null
                    ) {

                        resultado = "Ingresá un mes y año válidos."

                    } else {

                        scope.launch {

                            val (inicio, fin) =
                                rangoDelMes(mes, anio)

                            val horasMes =
                                horasDao.obtenerTodasLasHoras()
                                    .filter { it.fecha in inicio..fin }

                            val valesMes =
                                valeDao.obtenerTodosLosVales()
                                    .filter { it.fecha in inicio..fin }

                            val pagosMes =
                                pagoDao.obtenerPagosDelMes(
                                    inicio,
                                    fin
                                )

                            val brutoMes =
                                horasMes.sumOf { hora ->

                                    val empleado =
                                        empleados.firstOrNull {
                                            it.id == hora.empleadoId
                                        }

                                    hora.cantidadHoras *
                                            (empleado?.valorHora ?: 0)
                                }

                            val valesEntregados =
                                valesMes.sumOf { it.monto }

                            val pagado =
                                pagosMes.sumOf { it.netoPagado }

                            val valesDescontados =
                                pagosMes.sumOf { it.valesDescontados }

                            val pendientesVales =
                                valeDao.obtenerTodosLosVales()
                                    .sumOf { it.montoPendiente }

                            resultado = """
                                Sueldos generados por horas del mes:
                                ${formatearImporte(brutoMes)}

                                Vales entregados durante el mes:
                                ${formatearImporte(valesEntregados)}

                                Vales descontados en pagos del mes:
                                ${formatearImporte(valesDescontados)}

                                Dinero efectivamente pagado en el mes:
                                ${formatearImporte(pagado)}

                                Saldo total de vales todavía pendiente:
                                ${formatearImporte(pendientesVales)}"""
                        }
                    }

                }) {
                    Text("Calcular resumen")
                }

                if (resultado.isNotBlank()) {
                    Text(resultado)
                }
            }
        }
    }
}
@Composable
private fun BotonMenu(
    titulo: String,
    detalle: String,
    alPresionar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                titulo,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                detalle,
                style = MaterialTheme.typography.bodyMedium
            )
            Button(
                onClick = alPresionar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Abrir")
            }
        }
    }
}

@Composable
fun SelectorEmpleado(
    empleados: List<Empleado>,
    empleadoSeleccionadoId: Int?,
    onEmpleadoSeleccionado: (Empleado) -> Unit
) {
    var menuAbierto by remember {
        mutableStateOf(false)
    }

    val empleadoSeleccionado = empleados.find {
        it.id == empleadoSeleccionadoId
    }

    Box {
        OutlinedButton(
            onClick = {
                menuAbierto = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                empleadoSeleccionado?.nombre
                    ?: "Seleccionar empleado"
            )
        }

        DropdownMenu(
            expanded = menuAbierto,
            onDismissRequest = {
                menuAbierto = false
            }
        ) {
            empleados.forEach { empleado ->

                DropdownMenuItem(
                    text = {
                        Text(empleado.nombre)
                    },
                    onClick = {
                        onEmpleadoSeleccionado(empleado)
                        menuAbierto = false
                    }
                )
            }
        }
    }
}
@Composable
private fun Campo(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String
) {

    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

// BOTÓN PARA VOLVER

@Composable
private fun BotonVolver(
    alVolver: () -> Unit
) {

    Button(onClick = alVolver) {
        Text("Volver al inicio")
    }
}

// LISTA DE EMPLEADOS

@Composable
private fun ListaEmpleados(
    empleados: List<Empleado>
) {

    Text("Empleados cargados:")

    if (empleados.isEmpty()) {

        Text("Todavía no hay empleados.")

    } else {

        empleados.forEach { empleado ->

            Text(
                "ID ${empleado.id} - ${empleado.nombre} - " +
                        "${formatearImporte(empleado.valorHora.toDouble())}/hora"
            )
        }
    }
}

// FUNCIONES PARA FECHAS

private fun fechaHoyTexto(): String {

    return SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    ).format(Date())
}

private fun mesActualTexto(): String {

    return (
            Calendar.getInstance().get(Calendar.MONTH) + 1
            ).toString()
}

private fun anioActualTexto(): String {

    return Calendar.getInstance()
        .get(Calendar.YEAR)
        .toString()
}

private fun convertirFecha(texto: String): Long? {

    return try {

        val formato = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )

        formato.isLenient = false

        formato.parse(texto)?.time

    } catch (_: Exception) {

        null
    }
}

private fun formatearFecha(fecha: Long): String {

    return SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    ).format(Date(fecha))
}

// FORMATO DE DINERO
private fun formatearImporte(valor: Double): String {
    return NumberFormat.getCurrencyInstance(
        Locale.forLanguageTag("es-AR")
    ).format(valor)
}

// OBTENER EL PRIMER Y ÚLTIMO MILISEGUNDO DEL MES

private fun rangoDelMes(
    mes: Int,
    anio: Int
): Pair<Long, Long> {

    val inicio = Calendar.getInstance().apply {

        clear()

        set(
            anio,
            mes - 1,
            1,
            0,
            0,
            0
        )
    }

    val fin = Calendar.getInstance().apply {

        clear()

        set(
            anio,
            mes - 1,
            1,
            23,
            59,
            59
        )

        set(Calendar.MILLISECOND, 999)

        set(
            Calendar.DAY_OF_MONTH,
            getActualMaximum(Calendar.DAY_OF_MONTH)
        )
    }

    return inicio.timeInMillis to fin.timeInMillis
}
