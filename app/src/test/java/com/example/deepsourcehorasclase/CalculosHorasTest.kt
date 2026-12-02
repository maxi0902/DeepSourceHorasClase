package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Proyecto
import com.example.deepsourcehorasclase.model.Registro
import com.example.deepsourcehorasclase.model.Tarea
import com.example.deepsourcehorasclase.model.csvDeLaSemana
import com.example.deepsourcehorasclase.model.calcularMinutos
import com.example.deepsourcehorasclase.model.diasDeLaSemana
import com.example.deepsourcehorasclase.model.esperadoDeLaSemana
import com.example.deepsourcehorasclase.model.fechaCorta
import com.example.deepsourcehorasclase.model.fechaDesdeMillis
import com.example.deepsourcehorasclase.model.filtrarProyectos
import com.example.deepsourcehorasclase.model.hayErrores
import com.example.deepsourcehorasclase.model.haySemanaSiguiente
import com.example.deepsourcehorasclase.model.lunesDeLaSemana
import com.example.deepsourcehorasclase.model.millisDesdeFecha
import com.example.deepsourcehorasclase.model.minutosPorDia
import com.example.deepsourcehorasclase.model.minutosPorProyecto
import com.example.deepsourcehorasclase.model.minutosPorTarea
import com.example.deepsourcehorasclase.model.horasCortas
import com.example.deepsourcehorasclase.model.iniciales
import com.example.deepsourcehorasclase.model.rangoSemana
import com.example.deepsourcehorasclase.model.textoEstadoTarea
import com.example.deepsourcehorasclase.model.nombreTarea
import com.example.deepsourcehorasclase.model.proyectoDe
import com.example.deepsourcehorasclase.model.registrosDelDia
import com.example.deepsourcehorasclase.model.textoFaltan
import com.example.deepsourcehorasclase.model.textoTipoHora
import com.example.deepsourcehorasclase.model.totalMinutos
import com.example.deepsourcehorasclase.model.validarRegistro
import com.example.deepsourcehorasclase.model.textoRecordatorio
import com.example.deepsourcehorasclase.model.esDiaHabil
import com.example.deepsourcehorasclase.model.minutosHasta
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import java.time.LocalDateTime

//Este es el bloque que arma un registro de prueba
fun r(minutos: Int, fecha: String = "2026-11-23", proyectoId: Int = 1) =
    Registro(id = 1, usuarioId = 1, proyectoId = proyectoId, tareaId = 2, fecha = fecha, minutos = minutos, tipoHora = "REGULAR", descripcion = null)

//Este es el bloque de las pruebas de los cálculos y validaciones
class CalculosHorasTest : StringSpec({

    val hoy = "2026-11-23"

    "calcularMinutos acepta ceros, espacios y vacío" {
        calcularMinutos(" 2", "05") shouldBe 125
        calcularMinutos("", "30") shouldBe 30
    }

    "totalMinutos suma" {
        totalMinutos(listOf(r(240), r(90))) shouldBe 330
    }

    "registrosDelDia deja solo los de esa fecha" {
        registrosDelDia(listOf(r(60, "2026-11-23"), r(30, "2026-11-24")), "2026-11-24").size shouldBe 1
    }

    "minutosPorProyecto suma por proyecto" {
        minutosPorProyecto(listOf(r(60, proyectoId = 1), r(30, proyectoId = 2), r(15, proyectoId = 1))) shouldBe mapOf(1 to 75, 2 to 30)
    }

    "el lunes de un jueves" {
        lunesDeLaSemana("2026-11-26") shouldBe "2026-11-23"
    }

    "el lunes de un domingo es el anterior" {
        lunesDeLaSemana("2026-11-29") shouldBe "2026-11-23"
    }

    "diasDeLaSemana entrega 7 días" {
        val dias = diasDeLaSemana("2026-11-23")
        dias.size shouldBe 7
        dias.first() shouldBe "2026-11-23"
        dias.last() shouldBe "2026-11-29"
    }

    "esperado sin feriados es 45h" {
        esperadoDeLaSemana("2026-11-23", emptyList()) shouldBe 2700
    }

    "un feriado en día hábil descuenta 9h" {
        esperadoDeLaSemana("2026-12-07", listOf("2026-12-08")) shouldBe 2160
    }

    "un feriado en sábado no descuenta" {
        esperadoDeLaSemana("2026-11-23", listOf("2026-11-28")) shouldBe 2700
    }

    "minutosPorDia ubica cada registro en su día" {
        minutosPorDia(listOf(r(60, "2026-11-24")), diasDeLaSemana("2026-11-23")) shouldBe listOf(0, 60, 0, 0, 0, 0, 0)
    }

    "formulario vacío pide proyecto y tarea" {
        val errores = validarRegistro(null, null, "", "", hoy, hoy, 0)
        errores.proyecto shouldBe "Elige un proyecto"
        errores.tarea shouldBe "Elige una tarea"
    }

    "horas 25 fuera de rango" {
        validarRegistro(1, 2, "25", "0", hoy, hoy, 0).horas shouldBe "Usa un valor entre 0 y 24"
    }

    "minutos 75 fuera de rango" {
        validarRegistro(1, 2, "0", "75", hoy, hoy, 0).minutos shouldBe "Usa un valor entre 0 y 59"
    }

    "letras en horas" {
        validarRegistro(1, 2, "abc", "", hoy, hoy, 0).horas shouldBe "Escribe solo números"
    }

    "cero minutos" {
        validarRegistro(1, 2, "0", "0", hoy, hoy, 0).duracion shouldBe "Registra al menos 1 minuto"
    }

    "día futuro" {
        validarRegistro(1, 2, "1", "0", "2026-11-24", hoy, 0).fecha shouldBe "No puedes registrar horas en días futuros"
    }

    "superar 24h en el día" {
        validarRegistro(1, 2, "2", "0", hoy, hoy, 1380).duracion shouldBe "Con este registro superarías 24h en el día"
    }

    "formulario correcto no tiene errores" {
        hayErrores(validarRegistro(1, 2, "1", "30", hoy, hoy, 0)) shouldBe false
    }

    "proyecto desconocido no se cae" {
        proyectoDe(emptyMap(), 9).nombre shouldBe "Proyecto"
        nombreTarea(emptyMap(), 9) shouldBe "Tarea"
    }

    "texto del tipo de hora" {
        textoTipoHora("NO_FACTURABLE") shouldBe "No facturable"
    }

    "filtrar por texto y estado" {
        val lista = listOf(
            Proyecto(1, "Portal Cliente AFC", "AFC", 2, 35, "EN_CURSO", "2026-12-31", true, "#9B87F5"),
            Proyecto(2, "Integraciones Bambú", "Bambú", 2, 20, "EN_CURSO", "2026-11-30", false, "#4FB7A8"),
            Proyecto(6, "Migración SII 2025", "SII", 2, 100, "COMPLETADO", "2026-06-30", false, "#79BEEA")
        )
        filtrarProyectos(lista, "bambú", "EN_CURSO").map { it.id } shouldBe listOf(2)
    }

    "texto de los que faltan" {
        textoFaltan(listOf("Diego Fuentes", "Matías Herrera")) shouldBe "Faltan Diego Fuentes y Matías Herrera."
        textoFaltan(listOf("Diego Fuentes")) shouldBe "Falta Diego Fuentes."
        textoFaltan(emptyList()) shouldBe ""
    }

    "fechas y millis ida y vuelta" {
        fechaDesdeMillis(millisDesdeFecha("2026-11-23")) shouldBe "2026-11-23"
    }

    "texto del estado de la tarea" {
        textoEstadoTarea("TODO") shouldBe "Abierta"
        textoEstadoTarea("DOING") shouldBe "En curso"
        textoEstadoTarea("DONE") shouldBe "Completada"
        textoEstadoTarea("BACKLOG") shouldBe "Backlog"
    }

    "rango de la semana en texto" {
        rangoSemana("2026-11-23") shouldBe "23 nov – 29 nov"
        rangoSemana("2026-11-30") shouldBe "30 nov – 6 dic"
    }

    "horas cortas para el gráfico" {
        horasCortas(510) shouldBe "8:30"
        horasCortas(65) shouldBe "1:05"
        horasCortas(0) shouldBe "–"
    }

    "el CSV tiene cabecera y una fila por registro" {
        val afc = Proyecto(1, "Portal Cliente AFC", "AFC", 2, 35, "EN_CURSO", "2026-12-31", true, "#9B87F5")
        val daily = Tarea(2, 1, "Daily", "DOING", false, 1)
        val lineas = csvDeLaSemana(listOf(r(90)), mapOf(1 to afc), mapOf(2 to daily)).lines()
        lineas[0] shouldBe "﻿Fecha;Proyecto;Tarea;Tipo;Minutos;Horas"
        lineas[1] shouldBe "2026-11-23;Portal Cliente AFC;Daily;Regular;90;1h 30m"
    }

    "solo hay semana siguiente si es anterior a la actual" {
        haySemanaSiguiente("2026-11-16", "2026-11-26") shouldBe true
        haySemanaSiguiente("2026-11-23", "2026-11-26") shouldBe false
        haySemanaSiguiente("2026-11-30", "2026-11-26") shouldBe false
    }

    "iniciales del nombre" {
        iniciales("Luis Gómez") shouldBe "LG"
        iniciales("Ana") shouldBe "A"
    }

    "minutosPorTarea suma por tarea" {
        val registros = listOf(r(60).copy(tareaId = 7), r(30).copy(tareaId = 8), r(15).copy(tareaId = 7))
        minutosPorTarea(registros) shouldBe mapOf(7 to 75, 8 to 30)
    }

    "fecha corta para el título de Hoy" {
        fechaCorta("2026-11-24") shouldBe "mar 24 nov"
        fechaCorta("2026-11-30") shouldBe "lun 30 nov"
    }

    "textoRecordatorio dice cuánto falta para completar la jornada" {
        textoRecordatorio(330) shouldBe "Te faltan 3h 30m para completar la jornada"
        textoRecordatorio(0) shouldBe "Te faltan 9h 00m para completar la jornada"
    }

    "textoRecordatorio no avisa si la jornada está completa" {
        textoRecordatorio(540) shouldBe null
        textoRecordatorio(600) shouldBe null
    }

    "esDiaHabil descarta los fines de semana y los feriados" {
        esDiaHabil("2026-12-07", emptyList()) shouldBe true
        esDiaHabil("2026-12-12", emptyList()) shouldBe false
        esDiaHabil("2026-12-08", listOf("2026-12-08")) shouldBe false
    }

    "minutosHasta cuenta hasta la próxima vez que el reloj marque esa hora" {
        minutosHasta(18, 0, LocalDateTime.of(2026, 12, 7, 17, 30)) shouldBe 30L
        minutosHasta(18, 0, LocalDateTime.of(2026, 12, 7, 18, 0)) shouldBe 1440L
        minutosHasta(18, 0, LocalDateTime.of(2026, 12, 7, 20, 0)) shouldBe 1320L
    }
})
