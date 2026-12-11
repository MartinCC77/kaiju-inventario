package cl.duoc.kaiju.model

// Clase "padre": define qué tiene todo rol (un nombre, una descripción y sus permisos).
// Cada rol es una clase "hija" que decide sus propios permisos (polimorfismo).
sealed class Rol(val nombre: String, val descripcion: String) {

    // Cada hija la sobrescribe con su conjunto de permisos
    abstract val permisos: Set<Permiso>

    // Función común a todos los roles: pregunta si el rol tiene un permiso
    fun puede(permiso: Permiso): Boolean = permiso in permisos

    data object Admin : Rol("ADMIN", "Administrador") {
        override val permisos: Set<Permiso> = Permiso.entries.toSet()
    }

    data object Supervisor : Rol("SUPERVISOR", "Supervisor") {
        override val permisos: Set<Permiso> = setOf(
            Permiso.VER_PRODUCTOS,
            Permiso.GESTIONAR_PRODUCTOS,
            Permiso.GESTIONAR_MOVIMIENTOS,
            Permiso.GESTIONAR_VENTAS,
            Permiso.VER_RESUMEN,
            Permiso.VER_PERFIL
        )
    }

    data object Bodeguero : Rol("BODEGUERO", "Bodeguero") {
        override val permisos: Set<Permiso> = setOf(
            Permiso.VER_PRODUCTOS,
            Permiso.GESTIONAR_PRODUCTOS,
            Permiso.GESTIONAR_MOVIMIENTOS,
            Permiso.VER_PERFIL
        )
    }

    data object Vendedor : Rol("VENDEDOR", "Vendedor") {
        override val permisos: Set<Permiso> = setOf(
            Permiso.VER_PRODUCTOS,
            Permiso.GESTIONAR_VENTAS,
            Permiso.VER_PERFIL
        )
    }

    companion object {
        // Los 4 roles de la app
        val todos: List<Rol> = listOf(Admin, Supervisor, Bodeguero, Vendedor)

        // Convierte el texto que manda el servidor ("ADMIN", etc.) en un Rol.
        // Si el texto no se reconoce (o es el rol antiguo "USUARIO"), usa el de menos privilegios.
        fun desdeTexto(texto: String?): Rol =
            todos.firstOrNull { it.nombre.equals(texto?.trim(), ignoreCase = true) } ?: Vendedor
    }
}