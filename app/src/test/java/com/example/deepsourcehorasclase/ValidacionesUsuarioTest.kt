package com.example.deepsourcehorasclase

import com.example.deepsourcehorasclase.model.validarCargo
import com.example.deepsourcehorasclase.model.validarClave
import com.example.deepsourcehorasclase.model.validarCodigo
import com.example.deepsourcehorasclase.model.validarConfirmacion
import com.example.deepsourcehorasclase.model.validarCorreo
import com.example.deepsourcehorasclase.model.validarNombre
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

//Este es el bloque de las pruebas de las validaciones de los formularios de cuenta
class ValidacionesUsuarioTest : StringSpec({

    "el nombre necesita al menos 3 letras" {
        validarNombre("Al") shouldBe "Escribe tu nombre (mínimo 3 letras)"
        validarNombre("   ") shouldBe "Escribe tu nombre (mínimo 3 letras)"
        validarNombre("Ana Pérez") shouldBe null
    }

    "el correo necesita usuario, @ y dominio" {
        validarCorreo("luis.gomez") shouldBe "Ingresa un correo válido"
        validarCorreo("luis@") shouldBe "Ingresa un correo válido"
        validarCorreo("luis@deepsource") shouldBe "Ingresa un correo válido"
        validarCorreo(" luis.gomez@deepsource.cl ") shouldBe null
    }

    "el cargo no puede ir vacío" {
        validarCargo(" ") shouldBe "Escribe tu cargo"
        validarCargo("QA") shouldBe null
    }

    "la clave necesita 6 caracteres con letras y números" {
        validarClave("ab1") shouldBe "Mínimo 6 caracteres"
        validarClave("abcdef") shouldBe "Usa letras y números"
        validarClave("123456") shouldBe "Usa letras y números"
        validarClave("horas123") shouldBe null
    }

    "la confirmación tiene que ser igual a la clave" {
        validarConfirmacion("horas123", "") shouldBe "Las contraseñas no coinciden"
        validarConfirmacion("horas123", "horas124") shouldBe "Las contraseñas no coinciden"
        validarConfirmacion("horas123", "horas123") shouldBe null
    }

    "el código tiene exactamente 6 números" {
        validarCodigo("12345") shouldBe "El código tiene 6 números"
        validarCodigo("12a456") shouldBe "El código tiene 6 números"
        validarCodigo("123456") shouldBe null
    }
})
