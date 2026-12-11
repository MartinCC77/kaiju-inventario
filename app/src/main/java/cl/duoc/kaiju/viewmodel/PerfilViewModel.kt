package cl.duoc.kaiju.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.kaiju.data.remote.PerfilRequest
import cl.duoc.kaiju.data.remote.UsuarioResponse
import cl.duoc.kaiju.model.PerfilErrores
import cl.duoc.kaiju.model.PerfilUiState
import cl.duoc.kaiju.model.ResultadoApi
import cl.duoc.kaiju.repository.CuentaRepository
import cl.duoc.kaiju.utils.Sesion
import cl.duoc.kaiju.utils.ValidacionesCuenta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Las dependencias llegan por el constructor ("enchufes"): en las pruebas se usan falsas.
// guardarSesion actualiza la Sesion con los datos nuevos; por defecto usa la Sesion real.
class PerfilViewModel(
    private val repository: CuentaRepository,
    usuarioInicial: UsuarioResponse?,
    private val guardarSesion: (UsuarioResponse) -> Unit = Sesion::iniciar
) : ViewModel() {

    // El usuario tal como está guardado en el servidor (cambia después de guardar)
    private var usuarioActual: UsuarioResponse? = usuarioInicial

    private val _state = MutableStateFlow(
        PerfilUiState(
            nombre = usuarioInicial?.nombre ?: "",
            correo = usuarioInicial?.correo ?: ""
        )
    )
    val state: StateFlow<PerfilUiState> = _state.asStateFlow()

    // ---------- Eventos al escribir (limpian el error del campo y el aviso de éxito) ----------
    fun onNombreChanged(valor: String) {
        _state.update {
            it.copy(nombre = valor, mensajeExito = null, errores = it.errores.copy(nombre = null, general = null))
        }
    }

    fun onCorreoChanged(valor: String) {
        _state.update {
            it.copy(correo = valor, mensajeExito = null, errores = it.errores.copy(correo = null, general = null))
        }
    }

    fun onContrasenaActualChanged(valor: String) {
        _state.update {
            it.copy(
                contrasenaActual = valor, mensajeExito = null,
                errores = it.errores.copy(contrasenaActual = null, general = null)
            )
        }
    }

    fun onContrasenaNuevaChanged(valor: String) {
        _state.update {
            it.copy(
                contrasenaNueva = valor, mensajeExito = null,
                errores = it.errores.copy(contrasenaNueva = null, general = null)
            )
        }
    }

    fun onConfirmacionChanged(valor: String) {
        _state.update {
            it.copy(
                confirmacion = valor, mensajeExito = null,
                errores = it.errores.copy(confirmacion = null, general = null)
            )
        }
    }

    // ---------- Guardar los cambios ----------
    fun guardar() {
        val usuario = usuarioActual ?: return // sin sesión no hay nada que modificar
        val s = _state.value
        if (s.guardando) return

        // La contraseña solo cambia si se escribe una nueva
        val cambiaClave = s.contrasenaNueva.isNotBlank()

        // 1. Validar (la lógica está aquí, no en la pantalla)
        val errores = PerfilErrores(
            nombre = ValidacionesCuenta.nombre(s.nombre),
            correo = ValidacionesCuenta.correo(s.correo),
            contrasenaActual = if (cambiaClave && s.contrasenaActual.isBlank()) {
                "Escribe tu contraseña actual"
            } else null,
            contrasenaNueva = if (cambiaClave) ValidacionesCuenta.contrasena(s.contrasenaNueva) else null,
            confirmacion = if (cambiaClave) {
                ValidacionesCuenta.confirmacion(s.contrasenaNueva, s.confirmacion)
            } else null
        )
        if (errores != PerfilErrores()) {
            _state.update { it.copy(errores = errores, mensajeExito = null) }
            return
        }

        // 2. Enviar al servidor
        viewModelScope.launch {
            _state.update { it.copy(guardando = true, mensajeExito = null, errores = PerfilErrores()) }

            val datos = PerfilRequest(
                nombre = s.nombre.trim(),
                correo = s.correo.trim(),
                contrasenaActual = if (cambiaClave) s.contrasenaActual else null,
                contrasenaNueva = if (cambiaClave) s.contrasenaNueva else null
            )

            when (val resultado = repository.actualizarPerfil(usuario.id, datos)) {
                is ResultadoApi.Exito -> {
                    // Se actualiza la sesión para que toda la app vea los datos nuevos
                    usuarioActual = resultado.datos
                    guardarSesion(resultado.datos)
                    _state.update {
                        it.copy(
                            nombre = resultado.datos.nombre,
                            correo = resultado.datos.correo,
                            contrasenaActual = "", contrasenaNueva = "", confirmacion = "",
                            guardando = false,
                            mensajeExito = "Perfil actualizado"
                        )
                    }
                }

                is ResultadoApi.Error -> _state.update {
                    it.copy(guardando = false, errores = PerfilErrores(general = resultado.mensaje))
                }
            }
        }
    }

    // ---------- Fábrica: arma el ViewModel real con el usuario de la sesión ----------
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                PerfilViewModel(CuentaRepository(), Sesion.usuario.value)
            }
        }
    }
}