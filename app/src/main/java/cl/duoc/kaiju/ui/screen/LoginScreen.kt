package cl.duoc.kaiju.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.kaiju.ui.components.CampoTexto
import cl.duoc.kaiju.ui.components.MensajeError
import cl.duoc.kaiju.viewmodel.LoginViewModel
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Surface

@Composable
fun LoginScreen(
    onLoginExitoso: () -> Unit,
    onIrARegistro: () -> Unit = {},
    onIrARecuperar: () -> Unit = {},
    viewModel: LoginViewModel = viewModel(factory = LoginViewModel.Factory)
) {
    val estado by viewModel.state.collectAsState()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo de Kaiju: ícono de inventario sobre un círculo del color principal
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(88.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Inventory2,
                        contentDescription = "Logo de Kaiju Inventario",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
            Text("Kaiju Inventario", style = MaterialTheme.typography.headlineMedium)
            Text("Inicia sesión para continuar", style = MaterialTheme.typography.bodyMedium)

            CampoTexto(
                valor = estado.usuario, etiqueta = "Correo", icono = Icons.Filled.Person,
                error = estado.errores.usuario, onChange = viewModel::onUsuarioChanged,
                tipoTeclado = KeyboardType.Email
            )
            CampoTexto(
                valor = estado.clave, etiqueta = "Contraseña", icono = Icons.Filled.Lock,
                error = estado.errores.clave, onChange = viewModel::onClaveChanged,
                tipoTeclado = KeyboardType.Password, esClave = true
            )

            // Error general (usuario o clave incorrectos)
            estado.errores.credenciales?.let { MensajeError(it) }

            Button(
                onClick = { viewModel.iniciarSesion(onLoginExitoso) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Iniciar sesión")
            }

            // Enlaces a las otras pantallas de acceso
            TextButton(onClick = onIrARecuperar) { Text("¿Olvidaste tu contraseña?") }
            TextButton(onClick = onIrARegistro) { Text("¿No tienes cuenta? Regístrate") }

            // Ayuda para las pruebas
            Text(
                "Usuario de prueba: admin@kaiju.cl / kaiju123",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}