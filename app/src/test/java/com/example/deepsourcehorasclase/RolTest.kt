package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.Administrador
import com.example.deepsourcehorasclase.model.Lider
import com.example.deepsourcehorasclase.model.Practicante
import com.example.deepsourcehorasclase.model.Rol
import com.example.deepsourcehorasclase.model.Trabajador
import com.example.deepsourcehorasclase.model.Usuario
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

//Este es el bloque de las pruebas de los roles: herencia y polimorfismo
class RolTest : StringSpec({

    "cada código se convierte en su clase" {
        Rol.desde("PRACTICANTE").shouldBeInstanceOf<Practicante>()
        Rol.desde("DEV").shouldBeInstanceOf<Trabajador>()
        Rol.desde("LEADER").shouldBeInstanceOf<Lider>()
        Rol.desde("ADMIN").shouldBeInstanceOf<Administrador>()
    }

    "un código desconocido o null queda como practicante, el rol con menos permisos" {
        Rol.desde("JEFE").shouldBeInstanceOf<Practicante>()
        Rol.desde(null).shouldBeInstanceOf<Practicante>()
    }

    "el líder hereda del trabajador" {
        Lider().shouldBeInstanceOf<Trabajador>()
        Lider().puedeTomarTareas shouldBe true
    }

    "hay 4 roles con códigos distintos" {
        Rol.todos.map { it.codigo }.toSet() shouldBe setOf("PRACTICANTE", "DEV", "LEADER", "ADMIN")
    }

    "cada rol responde distinto a los mismos permisos (polimorfismo)" {
        Rol.todos.map { it.puedeTomarTareas } shouldBe listOf(false, true, true, false)
        Rol.todos.map { it.puedeVerEquipo } shouldBe listOf(false, false, true, false)
        Rol.todos.map { it.puedeAdministrarUsuarios } shouldBe listOf(false, false, false, true)
        Rol.todos.map { it.puedeRegistrarHoras } shouldBe listOf(true, true, true, false)
    }

    "las pestañas dependen del rol" {
        Practicante().pestanas() shouldBe listOf("hoy", "proyectos", "semana", "perfil")
        Trabajador().pestanas() shouldBe listOf("hoy", "proyectos", "semana", "perfil")
        Lider().pestanas() shouldBe listOf("hoy", "proyectos", "semana", "equipo", "perfil")
        Administrador().pestanas() shouldBe listOf("usuarios", "perfil")
    }

    "la primera pantalla es Hoy, salvo el administrador que parte en Usuarios" {
        Lider().rutaInicio() shouldBe "hoy"
        Administrador().rutaInicio() shouldBe "usuarios"
    }

    "cada rol tiene su descripción" {
        Rol.todos.map { it.descripcion() }.toSet().size shouldBe 4
    }

    "el usuario entrega su rol según el perfil" {
        Usuario(2, "Ana Pérez", "ana.perez@deepsource.cl", "LEADER", "Líder", null).rol.shouldBeInstanceOf<Lider>()
    }
})
