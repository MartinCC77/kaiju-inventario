package cl.duoc.kaiju.ui.navigation

import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import cl.duoc.kaiju.ui.screen.LoginScreen
import cl.duoc.kaiju.ui.screen.PrincipalScreen
import cl.duoc.kaiju.ui.screen.RecuperarScreen
import cl.duoc.kaiju.ui.screen.RegistroScreen
import cl.duoc.kaiju.utils.Sesion

// Pantallas que se ven antes de iniciar sesión
private enum class PantallaDeAcceso { LOGIN, REGISTRO, RECUPERAR }

@Composable
fun AppNavegacion() {
    // La pantalla se decide según la Sesion: si hay usuario, entra; si no, va a las de acceso
    val usuario by Sesion.usuario.collectAsState()
    var pantalla by rememberSaveable { mutableStateOf(PantallaDeAcceso.LOGIN) }

    if (usuario != null) {
        PrincipalScreen(onCerrarSesion = { Sesion.cerrar() })
    } else {
        // Crossfade: transición suave entre login, registro y recuperación
        Crossfade(targetState = pantalla, label = "pantallasDeAcceso") { actual ->
            when (actual) {
                PantallaDeAcceso.LOGIN -> LoginScreen(
                    onLoginExitoso = { }, // el login ya guarda la sesión por su cuenta
                    onIrARegistro = { pantalla = PantallaDeAcceso.REGISTRO },
                    onIrARecuperar = { pantalla = PantallaDeAcceso.RECUPERAR }
                )

                PantallaDeAcceso.REGISTRO -> RegistroScreen(
                    onVolver = { pantalla = PantallaDeAcceso.LOGIN }
                )

                PantallaDeAcceso.RECUPERAR -> RecuperarScreen(
                    onVolver = { pantalla = PantallaDeAcceso.LOGIN }
                )
            }
        }
    }
}