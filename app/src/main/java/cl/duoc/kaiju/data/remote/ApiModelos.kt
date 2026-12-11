package cl.duoc.kaiju.data.remote

import androidx.annotation.Keep

// Datos que la app envía y recibe del backend (los nombres coinciden con el JSON del servidor)
// @Keep evita que el optimizador (R8) cambie los nombres de los campos en el APK de release

@Keep
data class LoginRequest(val correo: String, val contrasena: String)

@Keep
data class UsuarioResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val rol: String
)

@Keep
data class UsuarioCrearRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val rol: String
)

// contrasena y rol son opcionales: si van null no se envían y el servidor conserva los actuales
@Keep
data class UsuarioActualizarRequest(
    val nombre: String,
    val correo: String,
    val contrasena: String? = null,
    val rol: String? = null
)

// Formato de los errores del servidor: {"mensaje": "..."}
@Keep
data class ErrorApi(val mensaje: String)


// ---------- Cuenta propia: registro, recuperación de contraseña y perfil ----------

@Keep
data class RegistroRequest(val nombre: String, val correo: String, val contrasena: String)

@Keep
data class RecuperarSolicitudRequest(val correo: String)

// codigoDemo: el servidor lo devuelve porque no hay servicio de correo (modo demostración)
@Keep
data class RecuperarSolicitudResponse(val mensaje: String, val codigoDemo: String)

@Keep
data class RecuperarConfirmarRequest(
    val correo: String,
    val codigo: String,
    val nuevaContrasena: String
)

@Keep
data class MensajeResponse(val mensaje: String)

// contrasenaActual y contrasenaNueva solo se envían si se quiere cambiar la contraseña
@Keep
data class PerfilRequest(
    val nombre: String,
    val correo: String,
    val contrasenaActual: String? = null,
    val contrasenaNueva: String? = null
)