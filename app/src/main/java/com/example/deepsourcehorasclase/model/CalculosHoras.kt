package com.example.deepsourcehorasclase.model

import com.example.deepsourcehorasclase.viewmodel.RegistroErrores
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

//Este es el bloque que suma las horas y los minutos escritos en el formulario
fun calcularMinutos(horas: String, minutos: String): Int {
    var total = 0
    val h = horas.trim().toIntOrNull()
    val m = minutos.trim().toIntOrNull()
    if (h != null && h >= 0 && h <= 24) total += h * 60
    if (m != null && m >= 0 && m <= 59) total += m
    return total
}

//Este es el bloque de validaciones del formulario de horas
fun validarRegistro(
    proyectoId: Int?,
    tareaId: Int?,
    horas: String,
    minutos: String,
    fecha: String,
    hoy: String,
    minutosYaEseDia: Int
): RegistroErrores {
    val h = horas.trim().toIntOrNull()
    val m = minutos.trim().toIntOrNull()

    //Este es el bloque que valida las horas
    var errorHoras: String? = null
    if (horas.isNotBlank() && h == null) {
        errorHoras = "Escribe solo números"
    } else if (h != null && (h < 0 || h > 24)) {
        errorHoras = "Usa un valor entre 0 y 24"
    }

    //Este es el bloque que valida los minutos
    var errorMinutos: String? = null
    if (minutos.isNotBlank() && m == null) {
        errorMinutos = "Escribe solo números"
    } else if (m != null && (m < 0 || m > 59)) {
        errorMinutos = "Usa un valor entre 0 y 59"
    }

    //Este es el bloque que valida el total del registro y del día
    var errorDuracion: String? = null
    if (errorHoras == null && errorMinutos == null) {
        val total = calcularMinutos(horas, minutos)
        if (total == 0) {
            errorDuracion = "Registra al menos 1 minuto"
        } else if (total > 24 * 60) {
            errorDuracion = "No puedes registrar más de 24 horas"
        } else if (minutosYaEseDia + total > 24 * 60) {
            errorDuracion = "Con este registro superarías 24h en el día"
        }
    }

    return RegistroErrores(
        proyecto = if (proyectoId == null) "Elige un proyecto" else null,
        tarea = if (tareaId == null) "Elige una tarea" else null,
        horas = errorHoras,
        minutos = errorMinutos,
        duracion = errorDuracion,
        fecha = if (fecha > hoy) "No puedes registrar horas en días futuros" else null
    )
}

//Este es el bloque que dice si quedó algún error
fun hayErrores(errores: RegistroErrores): Boolean {
    return listOfNotNull(
        errores.proyecto, errores.tarea, errores.horas,
        errores.minutos, errores.duracion, errores.fecha
    ).isNotEmpty()
}

//Este es el bloque que suma los minutos de una lista de registros
fun totalMinutos(registros: List<Registro>): Int {
    var total = 0
    for (registro in registros) {
        total += registro.minutos
    }
    return total
}

//Este es el bloque que deja solo los registros de un día
fun registrosDelDia(registros: List<Registro>, fecha: String): List<Registro> =
    registros.filter { it.fecha == fecha }

//Este es el bloque que suma los minutos de cada proyecto
fun minutosPorProyecto(registros: List<Registro>): Map<Int, Int> {
    val totales = mutableMapOf<Int, Int>()
    for (registro in registros) {
        totales[registro.proyectoId] = (totales[registro.proyectoId] ?: 0) + registro.minutos
    }
    return totales
}

//Este es el bloque que suma los minutos de cada tarea
fun minutosPorTarea(registros: List<Registro>): Map<Int, Int> {
    val totales = mutableMapOf<Int, Int>()
    for (registro in registros) {
        totales[registro.tareaId] = (totales[registro.tareaId] ?: 0) + registro.minutos
    }
    return totales
}

//Este es el bloque que convierte el código del estado de una tarea en texto
fun textoEstadoTarea(codigo: String): String = when (codigo) {
    "TODO" -> "Abierta"
    "DOING" -> "En curso"
    "DONE" -> "Completada"
    else -> "Backlog"
}

//Este es el bloque que entrega el lunes de la semana de una fecha
fun lunesDeLaSemana(fecha: String): String {
    val dia = LocalDate.parse(fecha)
    return dia.minusDays((dia.dayOfWeek.value - 1).toLong()).toString()
}

//Este es el bloque que entrega los 7 días de la semana, de lunes a domingo
fun diasDeLaSemana(lunes: String): List<String> {
    val inicio = LocalDate.parse(lunes)
    val dias = mutableListOf<String>()
    for (i in 0..6) {
        dias.add(inicio.plusDays(i.toLong()).toString())
    }
    return dias
}

//Este es el bloque que suma los minutos de cada día de la semana
fun minutosPorDia(registros: List<Registro>, dias: List<String>): List<Int> =
    dias.map { dia -> totalMinutos(registrosDelDia(registros, dia)) }

//Este es el bloque de las horas esperadas: la jornada por cada día hábil que no es feriado
fun esperadoDeLaSemana(lunes: String, feriados: List<String>, jornadaMinutos: Int = 540): Int {
    var esperado = 0
    for (dia in diasDeLaSemana(lunes)) {
        val diaSemana = LocalDate.parse(dia).dayOfWeek
        val esHabil = diaSemana != DayOfWeek.SATURDAY && diaSemana != DayOfWeek.SUNDAY
        if (esHabil && dia !in feriados) {
            esperado += jornadaMinutos
        }
    }
    return esperado
}

//Este es el bloque que busca un proyecto; si no está, entrega uno gris para no caerse
fun proyectoDe(proyectos: Map<Int, Proyecto>, id: Int): Proyecto =
    proyectos[id] ?: Proyecto(id, "Proyecto", "", 0, 0, "EN_CURSO", "", false, "#8A93A6")

//Este es el bloque que busca el nombre de una tarea; si no está, entrega "Tarea"
fun nombreTarea(tareas: Map<Int, Tarea>, id: Int): String =
    tareas[id]?.nombre ?: "Tarea"

//Este es el bloque que convierte el código del tipo de hora en texto
fun textoTipoHora(codigo: String): String = when (codigo) {
    "EXTRA" -> "Extra"
    "NO_FACTURABLE" -> "No facturable"
    else -> "Regular"
}

//Este es el bloque que filtra los proyectos por estado y por texto (nombre o cliente)
fun filtrarProyectos(proyectos: List<Proyecto>, busqueda: String, estado: String): List<Proyecto> =
    proyectos.filter {
        it.estado == estado && (busqueda.isBlank() ||
            it.nombre.contains(busqueda.trim(), ignoreCase = true) ||
            it.cliente.contains(busqueda.trim(), ignoreCase = true))
    }

//Este es el bloque del CSV de la semana: separado por ";" y con BOM para que Excel lea bien las tildes
fun csvDeLaSemana(registros: List<Registro>, proyectos: Map<Int, Proyecto>, tareas: Map<Int, Tarea>): String {
    val lineas = mutableListOf("﻿Fecha;Proyecto;Tarea;Tipo;Minutos;Horas")
    for (registro in registros) {
        lineas.add(
            "${registro.fecha};${proyectoDe(proyectos, registro.proyectoId).nombre};" +
                "${nombreTarea(tareas, registro.tareaId)};${textoTipoHora(registro.tipoHora)};" +
                "${registro.minutos};${formatearHoras(registro.minutos)}"
        )
    }
    return lineas.joinToString("\n")
}

//Este es el bloque de las iniciales de una persona, por ejemplo "LG" para Luis Gómez
fun iniciales(nombre: String): String =
    nombre.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

//Este es el bloque del texto de quiénes faltan por registrar hoy
fun textoFaltan(nombres: List<String>): String = when (nombres.size) {
    0 -> ""
    1 -> "Falta ${nombres[0]}."
    else -> "Faltan ${nombres.dropLast(1).joinToString(", ")} y ${nombres.last()}."
}

//Este es el bloque que dice si se puede avanzar a la semana siguiente (nunca más allá de la actual)
fun haySemanaSiguiente(lunes: String, hoy: String): Boolean = lunes < lunesDeLaSemana(hoy)

//Este es el bloque del rango de la semana en texto, por ejemplo "23 nov – 29 nov"
fun rangoSemana(lunes: String): String {
    val meses = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    val inicio = LocalDate.parse(lunes)
    val fin = inicio.plusDays(6)
    return "${inicio.dayOfMonth} ${meses[inicio.monthValue - 1]} – ${fin.dayOfMonth} ${meses[fin.monthValue - 1]}"
}

//Este es el bloque de las horas cortas del gráfico, por ejemplo "8:30" (o "–" si no hay horas)
fun horasCortas(minutos: Int): String {
    if (minutos == 0) return "–"
    val resto = minutos % 60
    return "${minutos / 60}:${if (resto < 10) "0$resto" else "$resto"}"
}

//Este es el bloque que convierte los milisegundos del calendario en una fecha "2026-11-23"
fun fechaDesdeMillis(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toString()

//Este es el bloque que convierte una fecha en los milisegundos que usa el calendario
fun millisDesdeFecha(fecha: String): Long =
    LocalDate.parse(fecha).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

//Este es el bloque de la fecha corta del título de Hoy, por ejemplo "mar 24 nov"
fun fechaCorta(fecha: String): String {
    val dias = listOf("lun", "mar", "mié", "jue", "vie", "sáb", "dom")
    val meses = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
    val dia = LocalDate.parse(fecha)
    return "${dias[dia.dayOfWeek.value - 1]} ${dia.dayOfMonth} ${meses[dia.monthValue - 1]}"
}

//Este es el bloque del texto del recordatorio: cuánto falta para la jornada, o null si ya está completa
fun textoRecordatorio(minutosHoy: Int, jornadaMinutos: Int = 540): String? {
    if (minutosHoy >= jornadaMinutos) {
        return null
    }
    return "Te faltan ${formatearHoras(jornadaMinutos - minutosHoy)} para completar la jornada"
}

//Este es el bloque que dice si un día es hábil: de lunes a viernes y sin feriado
fun esDiaHabil(fecha: String, feriados: List<String>): Boolean {
    val diaSemana = LocalDate.parse(fecha).dayOfWeek
    return diaSemana != DayOfWeek.SATURDAY && diaSemana != DayOfWeek.SUNDAY && fecha !in feriados
}

//Este es el bloque de los minutos que faltan para la próxima vez que el reloj marque esa hora (si ya pasó, cuenta hasta mañana)
fun minutosHasta(hora: Int, minuto: Int, ahora: LocalDateTime): Long {
    var proxima = ahora.toLocalDate().atTime(hora, minuto)
    if (!proxima.isAfter(ahora)) {
        proxima = proxima.plusDays(1)
    }
    return Duration.between(ahora, proxima).toMinutes()
}
