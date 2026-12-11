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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import cl.duoc.kaiju.viewmodel.RecuperarViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarScreen(
    onVolver: () -> Unit,
    viewModel: RecuperarViewModel = viewModel(factory = RecuperarViewModel.Factory)
) {
    val estado by viewModel.state.collectAsState()

    // Al volver se limpia todo, para que la próxima vez empiece desde el paso 1
    val volver = {
        viewModel.reiniciar()
        onVolver()
    }
    // El botón "atrás" del celular también vuelve al login
    BackHandler(onBack = volver)

    // Qué vista mostrar: 1 = pedir código, 2 = escribir código y contraseña, 3 = terminado
    val vista = if (estado.completado) 3 else estado.paso

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
                navigationIcon = {
                    IconButton(onClick = volver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        // Crossfade: desvanecimiento suave al pasar de un paso al siguiente
        Crossfade(
            targetState = vista,
            label = "pasosDeRecuperacion",
            modifier = Modifier.padding(padding)
        ) { actual ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                when (actual) {
                    // ----- Paso 1: pedir el código -----
                    1 -> {
                        Text(
                            "Escribe tu correo y te generaremos un código para cambiar tu contraseña.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        CampoTexto(
                            valor = estado.correo, etiqueta = "Correo", icono = Icons.Filled.Email,
                            error = estado.errores.correo, onChange = viewModel::onCorreoChanged,
                            tipoTeclado = KeyboardType.Email
                        )
                        estado.errores.general?.let { MensajeError(it) }
                        Button(
                            onClick = viewModel::solicitarCodigo,
                            enabled = !estado.cargando,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (estado.cargando) "Enviando..." else "Enviar código")
                        }
                    }

                    // ----- Paso 2: código y contraseña nueva -----
                    2 -> {
                        // Modo demostración: no hay envío de correo, por eso el código se muestra aquí
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    "Código de demostración: ${estado.codigoDemo ?: ""}",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    "Vale por 10 minutos. En una app real este código llegaría por correo electrónico.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                        CampoTexto(
                            valor = estado.codigo, etiqueta = "Código de 6 dígitos", icono = Icons.Filled.Lock,
                            error = estado.errores.codigo, onChange = viewModel::onCodigoChanged,
                            tipoTeclado = KeyboardType.Number
                        )
                        CampoTexto(
                            valor = estado.contrasena, etiqueta = "Contraseña nueva", icono = Icons.Filled.Lock,
                            error = estado.errores.contrasena, onChange = viewModel::onContrasenaChanged,
                            tipoTeclado = KeyboardType.Password, esClave = true
                        )
                        CampoTexto(
                            valor = estado.confirmacion, etiqueta = "Repite la contraseña", icono = Icons.Filled.Lock,
                            error = estado.errores.confirmacion, onChange = viewModel::onConfirmacionChanged,
                            tipoTeclado = KeyboardType.Password, esClave = true
                        )
                        estado.errores.general?.let { MensajeError(it) }
                        Button(
                            onClick = viewModel::confirmar,
                            enabled = !estado.cargando,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (estado.cargando) "Guardando..." else "Cambiar contraseña")
                        }
                        TextButton(onClick = viewModel::cambiarCorreo) { Text("Usar otro correo") }
                    }

                    // ----- Terminado -----
                    else -> {
                        MensajeExito("Contraseña actualizada. Ya puedes iniciar sesión con la nueva.")
                        Button(onClick = volver, modifier = Modifier.fillMaxWidth()) {
                            Text("Volver a iniciar sesión")
                        }
                    }
                }
            }
        }
    }
}