package cl.duoc.kaiju.model

import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe

class RolTest : StringSpec({

    "reconoce cada rol a partir del texto del servidor" {
        Rol.desdeTexto("ADMIN") shouldBe Rol.Admin
        Rol.desdeTexto("SUPERVISOR") shouldBe Rol.Supervisor
        Rol.desdeTexto("BODEGUERO") shouldBe Rol.Bodeguero
        Rol.desdeTexto("VENDEDOR") shouldBe Rol.Vendedor
    }

    "ignora mayúsculas y espacios al reconocer el rol" {
        Rol.desdeTexto("  admin ") shouldBe Rol.Admin
    }

    "un rol desconocido, vacío o nulo se trata como Vendedor" {
        Rol.desdeTexto("INVENTADO") shouldBe Rol.Vendedor
        Rol.desdeTexto("") shouldBe Rol.Vendedor
        Rol.desdeTexto(null) shouldBe Rol.Vendedor
    }

    "el rol antiguo USUARIO se trata como Vendedor" {
        Rol.desdeTexto("USUARIO") shouldBe Rol.Vendedor
    }

    "hay 4 roles con nombres distintos" {
        Rol.todos.map { it.nombre }.toSet().size shouldBe 4
    }

    "cada rol tiene privilegios diferentes" {
        Rol.todos.map { it.permisos }.toSet().size shouldBe 4
    }

    "el administrador puede hacer todo" {
        Permiso.entries.all { Rol.Admin.puede(it) } shouldBe true
    }

    "solo el administrador gestiona usuarios" {
        Rol.todos.filter { it.puede(Permiso.GESTIONAR_USUARIOS) } shouldBe listOf(Rol.Admin)
    }

    "el supervisor ve el resumen pero no gestiona usuarios" {
        Rol.Supervisor.puede(Permiso.VER_RESUMEN) shouldBe true
        Rol.Supervisor.puede(Permiso.GESTIONAR_USUARIOS) shouldBe false
    }

    "el bodeguero mueve el stock pero no vende" {
        Rol.Bodeguero.puede(Permiso.GESTIONAR_MOVIMIENTOS) shouldBe true
        Rol.Bodeguero.puede(Permiso.GESTIONAR_VENTAS) shouldBe false
    }

    "el vendedor vende pero no gestiona productos ni movimientos" {
        Rol.Vendedor.puede(Permiso.GESTIONAR_VENTAS) shouldBe true
        Rol.Vendedor.puede(Permiso.GESTIONAR_PRODUCTOS) shouldBe false
        Rol.Vendedor.puede(Permiso.GESTIONAR_MOVIMIENTOS) shouldBe false
    }

    "todos los roles pueden ver los productos" {
        Rol.todos.all { it.puede(Permiso.VER_PRODUCTOS) } shouldBe true
    }

    "todos los roles pueden ver su perfil" {
        Rol.todos.all { it.puede(Permiso.VER_PERFIL) } shouldBe true
    }
})