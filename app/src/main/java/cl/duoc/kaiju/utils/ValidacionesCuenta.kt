package cl.duoc.kaiju.utils

private val CORREO_VALIDO = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")

// Validaciones de los formularios de cuenta (registro, recuperación y perfil).
// Cada función devuelve el mensaje de error, o null si el dato es correcto.
// Están fuera de las pantallas para poder probarlas sin ejecutar la app.
object ValidacionesCuenta {

    fun nombre(valor: String): String? = when {
        valor.isBlank() -> "El nombre es requerido"
        valor.trim().length > 100 -> "Máximo 100 caracteres"
        else -> null
    }

    fun correo(valor: String): String? = when {
        valor.isBlank() -> "El correo es requerido"
        !CORREO_VALIDO.matches(valor.trim()) -> "El correo no tiene un formato válido"
        else -> null
    }

    fun contrasena(valor: String): String? = when {
        valor.isBlank() -> "La contraseña es requerida"
        valor.length < 6 -> "Debe tener al menos 6 caracteres"
        valor.length > 72 -> "Máximo 72 caracteres"
        else -> null
    }

    fun confirmacion(clave: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Repite la contraseña"
        clave != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

    fun codigo(valor: String): String? = when {
        valor.isBlank() -> "El código es requerido"
        valor.trim().length != 6 || !valor.trim().all { it.isDigit() } -> "El código tiene 6 dígitos"
        else -> null
    }
}