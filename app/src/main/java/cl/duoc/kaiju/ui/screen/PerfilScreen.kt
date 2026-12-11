package cl.duoc.kaiju.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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
import cl.duoc.kaiju.model.Rol
import cl.duoc.kaiju.ui.components.CampoTexto
import cl.duoc.kaiju.ui.components.MensajeError
import cl.duoc.kaiju.ui.components.MensajeExito
import cl.duoc.kaiju.utils.Sesion
import cl.duoc.kaiju.viewmodel.PerfilViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(onCerrarSesion: () -> Unit = {}) {
    val usuario by Sesion.usuario.collectAsState()

    // La "key" hace que cada usuario tenga su propio ViewModel:
    // así, al cerrar sesión y entrar con otra cuenta, no se muestran los datos de la anterior.
    val viewModel: PerfilViewModel = viewModel(
        key = "perfil-${usuario?.id}",
        factory = PerfilViewModel.Factory
    )
    val estado by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kaiju · Mi perfil") },
                actions = {
                    IconButton(onClick = onCerrarSesion) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Tarjeta con quién soy y qué rol tengo (el rol no se puede editar desde aquí)
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Column {
                        Text(usuario?.nombre ?: "", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Rol: ${Rol.desdeTexto(usuario?.rol).descripcion}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            Text("Datos personales", style = MaterialTheme.typography.titleMedium)
            CampoTexto(
                valor = estado.nombre, etiqueta = "Nombre", icono = Icons.Filled.Person,
                error = estado.errores.nombre, onChange = viewModel::onNombreChanged
            )
            CampoTexto(
                valor = estado.correo, etiqueta = "Correo", icono = Icons.Filled.Email,
                error = estado.errores.correo, onChange = viewModel::onCorreoChanged,
                tipoTeclado = KeyboardType.Email
            )

            Text("Cambiar contraseña (opcional)", style = MaterialTheme.typography.titleMedium)
            CampoTexto(
                valor = estado.contrasenaActual, etiqueta = "Contraseña actual", icono = Icons.Filled.Lock,
                error = estado.errores.contrasenaActual, onChange = viewModel::onContrasenaActualChanged,
                tipoTeclado = KeyboardType.Password, esClave = true
            )
            CampoTexto(
                valor = estado.contrasenaNueva, etiqueta = "Contraseña nueva", icono = Icons.Filled.Lock,
                error = estado.errores.contrasenaNueva, onChange = viewModel::onContrasenaNuevaChanged,
                tipoTeclado = KeyboardType.Password, esClave = true
            )
            CampoTexto(
                valor = estado.confirmacion, etiqueta = "Repite la contraseña nueva", icono = Icons.Filled.Lock,
                error = estado.errores.confirmacion, onChange = viewModel::onConfirmacionChanged,
                tipoTeclado = KeyboardType.Password, esClave = true
            )

            // Error devuelto por el servidor (por ejemplo, contraseña actual incorrecta)
            estado.errores.general?.let { MensajeError(it) }

            // Aviso de éxito con animación de aparición
            AnimatedVisibility(visible = estado.mensajeExito != null) {
                MensajeExito(estado.mensajeExito ?: "")
            }

            Button(
                onClick = viewModel::guardar,
                enabled = !estado.guardando,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (estado.guardando) "Guardando..." else "Guardar cambios")
            }
        }
    }
}