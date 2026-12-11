package cl.duoc.kaiju.utils

import cl.duoc.kaiju.data.remote.UsuarioResponse
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class SesionTest : StringSpec({

    // La Sesion es global: se limpia después de cada prueba para que no se mezclen
    afterTest { Sesion.cerrar() }

    "al iniciar sesión queda guardado el usuario conectado" {
        val usuario = UsuarioResponse(1, "Administrador", "admin@kaiju.cl", "ADMIN")

        Sesion.iniciar(usuario)

        Sesion.usuario.value shouldBe usuario
    }

    "al cerrar sesión no queda ningún usuario" {
        Sesion.iniciar(UsuarioResponse(1, "Administrador", "admin@kaiju.cl", "ADMIN"))

        Sesion.cerrar()

        Sesion.usuario.value shouldBe null
    }
})