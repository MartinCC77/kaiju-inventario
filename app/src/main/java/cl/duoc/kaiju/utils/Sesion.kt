package cl.duoc.kaiju.utils

import cl.duoc.kaiju.data.remote.UsuarioResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Guarda quién inició sesión (el "brazalete"). Si es null, nadie ha entrado.
// Es un object: hay una sola sesión para toda la app.
object Sesion {
    private val _usuario = MutableStateFlow<UsuarioResponse?>(null)

    // Las pantallas leen el usuario desde aquí, pero no pueden modificarlo
    val usuario: StateFlow<UsuarioResponse?> = _usuario.asStateFlow()

    fun iniciar(usuario: UsuarioResponse) {
        _usuario.value = usuario
    }

    fun cerrar() {
        _usuario.value = null
    }
}