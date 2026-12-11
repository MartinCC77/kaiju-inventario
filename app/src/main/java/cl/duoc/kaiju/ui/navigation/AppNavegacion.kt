package cl.duoc.kaiju.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import cl.duoc.kaiju.ui.screen.LoginScreen
import cl.duoc.kaiju.ui.screen.PrincipalScreen
import cl.duoc.kaiju.utils.Sesion

@Composable
fun AppNavegacion() {
    // La pantalla se decide según la Sesion: si hay usuario, entra; si no, va al login
    val usuario by Sesion.usuario.collectAsState()

    if (usuario != null) {
        PrincipalScreen(onCerrarSesion = { Sesion.cerrar() })
    } else {
        // El login ya guarda la sesión por su cuenta, por eso aquí no hay nada más que hacer
        LoginScreen(onLoginExitoso = { })
    }
}