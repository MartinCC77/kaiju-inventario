package cl.duoc.kaiju.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.kaiju.data.remote.RecuperarConfirmarRequest
import cl.duoc.kaiju.model.RecuperarErrores
import cl.duoc.kaiju.model.RecuperarUiState
import cl.duoc.kaiju.model.ResultadoApi
import cl.duoc.kaiju.repository.CuentaRepository
import cl.duoc.kaiju.utils.ValidacionesCuenta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Recuperar la contraseña tiene dos pasos:
//  1. escribir el correo y pedir un código
//  2. escribir el código y la contraseña nueva
class RecuperarViewModel(
    private val repository: CuentaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RecuperarUiState())
    val state: StateFlow<RecuperarUiState> = _state.asStateFlow()

    // ---------- Eventos al escribir (limpian el error del campo) ----------
    fun onCorreoChanged(valor: String) {
        _state.update { it.copy(correo = valor, errores = it.errores.copy(correo = null, general = null)) }
    }

    fun onCodigoChanged(valor: String) {
        _state.update { it.copy(codigo = valor, errores = it.errores.copy(codigo = null, general = null)) }
    }

    fun onContrasenaChanged(valor: String) {
        _state.update { it.copy(contrasena = valor, errores = it.errores.copy(contrasena = null, general = null)) }
    }

    fun onConfirmacionChanged(valor: String) {
        _state.update { it.copy(confirmacion = valor, errores = it.errores.copy(confirmacion = null, general = null)) }
    }

    // ---------- Paso 1: pedir el código ----------
    fun solicitarCodigo() {
        val s = _state.value
        if (s.cargando) return

        val errorCorreo = ValidacionesCuenta.correo(s.correo)
        if (errorCorreo != null) {
            _state.update { it.copy(errores = RecuperarErrores(correo = errorCorreo)) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(cargando = true, errores = RecuperarErrores()) }
            when (val resultado = repository.solicitarRecuperacion(s.correo.trim())) {
                is ResultadoApi.Exito -> _state.update {
                    it.copy(cargando = false, paso = 2, codigoDemo = resultado.datos.codigoDemo)
                }

                is ResultadoApi.Error -> _state.update {
                    it.copy(cargando = false, errores = RecuperarErrores(general = resultado.mensaje))
                }
            }
        }
    }

    // ---------- Paso 2: cambiar la contraseña con el código ----------
    fun confirmar() {
        val s = _state.value
        if (s.cargando) return

        val errores = RecuperarErrores(
            codigo = ValidacionesCuenta.codigo(s.codigo),
            contrasena = ValidacionesCuenta.contrasena(s.contrasena),
            confirmacion = ValidacionesCuenta.confirmacion(s.contrasena, s.confirmacion)
        )
        if (errores != RecuperarErrores()) {
            _state.update { it.copy(errores = errores) }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(cargando = true, errores = RecuperarErrores()) }
            val datos = RecuperarConfirmarRequest(s.correo.trim(), s.codigo.trim(), s.contrasena)
            when (val resultado = repository.confirmarRecuperacion(datos)) {
                is ResultadoApi.Exito -> _state.update { it.copy(cargando = false, completado = true) }
                is ResultadoApi.Error -> _state.update {
                    it.copy(cargando = false, errores = RecuperarErrores(general = resultado.mensaje))
                }
            }
        }
    }

    // Vuelve al paso 1 para usar otro correo
    fun cambiarCorreo() {
        _state.update {
            it.copy(
                paso = 1, codigo = "", contrasena = "", confirmacion = "",
                codigoDemo = null, errores = RecuperarErrores()
            )
        }
    }

    // Deja todo vacío (se usa al salir de la pantalla)
    fun reiniciar() {
        _state.value = RecuperarUiState()
    }

    // ---------- Fábrica: arma el ViewModel real ----------
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RecuperarViewModel(CuentaRepository())
            }
        }
    }
}