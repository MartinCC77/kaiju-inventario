package cl.duoc.kaiju.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import cl.duoc.kaiju.ui.components.MensajeExito
import cl.duoc.kaiju.viewmodel.RegistroViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    viewModel: RegistroViewModel = viewModel(factory = RegistroViewModel.Factory)
) {
    val estado by viewModel.state.collectAsState()

    // Al volver se limpia el formulario, para que la próxima vez aparezca vacío
    val volver = {
        viewModel.reiniciar()
        onVolver()
    }
    // El botón "atrás" del celular también vuelve al login (en vez de cerrar la app)
    BackHandler(onBack = volver)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(onClick = volver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        // Crossfade: desvanecimiento suave entre el formulario y el mensaje de éxito
        Crossfade(
            targetState = estado.registrado,
            label = "registroExitoso",
            modifier = Modifier.padding(padding)
        ) { registrado ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (registrado) {
                    MensajeExito("Cuenta creada. Ya puedes iniciar sesión.")
                    Button(onClick = volver, modifier = Modifier.fillMaxWidth()) {
                        Text("Ir a iniciar sesión")
                    }
                } else {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("Registro de usuario", style = MaterialTheme.typography.headlineSmall)

                    CampoTexto(
                        valor = estado.nombre, etiqueta = "Nombre", icono = Icons.Filled.Person,
                        error = estado.errores.nombre, onChange = viewModel::onNombreChanged
                    )
                    CampoTexto(
                        valor = estado.correo, etiqueta = "Correo", icono = Icons.Filled.Email,
                        error = estado.errores.correo, onChange = viewModel::onCorreoChanged,
                        tipoTeclado = KeyboardType.Email
                    )
                    CampoTexto(
                        valor = estado.contrasena, etiqueta = "Contraseña", icono = Icons.Filled.Lock,
                        error = estado.errores.contrasena, onChange = viewModel::onContrasenaChanged,
                        tipoTeclado = KeyboardType.Password, esClave = true
                    )
                    CampoTexto(
                        valor = estado.confirmacion, etiqueta = "Repite la contraseña", icono = Icons.Filled.Lock,
                        error = estado.errores.confirmacion, onChange = viewModel::onConfirmacionChanged,
                        tipoTeclado = KeyboardType.Password, esClave = true
                    )

                    // Error devuelto por el servidor (por ejemplo, correo ya registrado)
                    estado.errores.general?.let { MensajeError(it) }

                    Button(
                        onClick = viewModel::registrar,
                        enabled = !estado.guardando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (estado.guardando) "Creando cuenta..." else "Crear cuenta")
                    }

                    Text(
                        "Las cuentas nuevas se crean con el rol Vendedor. Un administrador puede cambiarlo después.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}