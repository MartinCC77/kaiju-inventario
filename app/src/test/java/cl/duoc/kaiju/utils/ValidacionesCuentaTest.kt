package cl.duoc.kaiju.utils

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class ValidacionesCuentaTest : StringSpec({

    "un nombre vacío es un error" {
        ValidacionesCuenta.nombre("   ") shouldBe "El nombre es requerido"
    }

    "un nombre de más de 100 caracteres es un error" {
        ValidacionesCuenta.nombre("a".repeat(101)) shouldBe "Máximo 100 caracteres"
    }

    "un nombre correcto no tiene error" {
        ValidacionesCuenta.nombre("Martin Cortes") shouldBe null
    }

    "un correo vacío es un error" {
        ValidacionesCuenta.correo("") shouldBe "El correo es requerido"
    }

    "un correo sin arroba es un error de formato" {
        ValidacionesCuenta.correo("martin.kaiju.cl") shouldBe "El correo no tiene un formato válido"
    }

    "un correo correcto no tiene error" {
        ValidacionesCuenta.correo("  admin@kaiju.cl ") shouldBe null
    }

    "una contraseña vacía es un error" {
        ValidacionesCuenta.contrasena("") shouldBe "La contraseña es requerida"
    }

    "una contraseña de menos de 6 caracteres es un error" {
        ValidacionesCuenta.contrasena("abc12") shouldBe "Debe tener al menos 6 caracteres"
    }

    "una contraseña de más de 72 caracteres es un error" {
        ValidacionesCuenta.contrasena("a".repeat(73)) shouldBe "Máximo 72 caracteres"
    }

    "una contraseña de 6 caracteres es correcta" {
        ValidacionesCuenta.contrasena("abc123") shouldBe null
    }

    "repetir la contraseña vacío es un error" {
        ValidacionesCuenta.confirmacion("abc123", "") shouldBe "Repite la contraseña"
    }

    "si las contraseñas no coinciden es un error" {
        ValidacionesCuenta.confirmacion("abc123", "abc124") shouldBe "Las contraseñas no coinciden"
    }

    "si las contraseñas coinciden no hay error" {
        ValidacionesCuenta.confirmacion("abc123", "abc123") shouldBe null
    }

    "un código vacío es un error" {
        ValidacionesCuenta.codigo("") shouldBe "El código es requerido"
    }

    "un código con menos de 6 dígitos es un error" {
        ValidacionesCuenta.codigo("12345") shouldBe "El código tiene 6 dígitos"
    }

    "un código con letras es un error" {
        ValidacionesCuenta.codigo("12a456") shouldBe "El código tiene 6 dígitos"
    }

    "un código de 6 dígitos es correcto" {
        ValidacionesCuenta.codigo("012345") shouldBe null
    }
})