package cl.duoc.kaiju.model

// Estados de las pantallas de cuenta: lo que la pantalla muestra en cada momento.

// ---------- Registro ----------
data class RegistroErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val contrasena: String? = null,
    val confirmacion: String? = null,
    val general: String? = null // error devuelto por el servidor (por ejemplo, correo repetido)
)

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val confirmacion: String = "",
    val guardando: Boolean = false,
    val registrado: Boolean = false,
    val errores: RegistroErrores = RegistroErrores()
)

// ---------- Recuperar contraseña ----------
data class RecuperarErrores(
    val correo: String? = null,
    val codigo: String? = null,
    val contrasena: String? = null,
    val confirmacion: String? = null,
    val general: String? = null
)

data class RecuperarUiState(
    val paso: Int = 1, // 1 = pedir el código, 2 = escribir el código y la contraseña nueva
    val correo: String = "",
    val codigo: String = "",
    val contrasena: String = "",
    val confirmacion: String = "",
    val codigoDemo: String? = null, // el servidor lo devuelve porque no hay envío de correo
    val cargando: Boolean = false,
    val completado: Boolean = false,
    val errores: RecuperarErrores = RecuperarErrores()
)

// ---------- Perfil ----------
data class PerfilErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val contrasenaActual: String? = null,
    val contrasenaNueva: String? = null,
    val confirmacion: String? = null,
    val general: String? = null
)

data class PerfilUiState(
    val nombre: String = "",
    val correo: String = "",
    val contrasenaActual: String = "",
    val contrasenaNueva: String = "",
    val confirmacion: String = "",
    val guardando: Boolean = false,
    val mensajeExito: String? = null,
    val errores: PerfilErrores = PerfilErrores()
)