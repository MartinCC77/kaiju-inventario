package cl.duoc.kaiju.model

import cl.duoc.kaiju.data.remote.UsuarioResponse

// Resultados posibles al iniciar sesión.
// sealed interface: solo existen estos tres. Es el mismo estilo que ResultadoApi.
sealed interface ResultadoLogin {
    // Ahora el resultado correcto trae al usuario (con su rol)
    data class Correcto(val usuario: UsuarioResponse) : ResultadoLogin
    data object CredencialesInvalidas : ResultadoLogin
    data object SinConexion : ResultadoLogin
}