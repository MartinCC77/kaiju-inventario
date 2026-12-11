package cl.duoc.kaiju.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.duoc.kaiju.data.remote.RegistroRequest
import cl.duoc.kaiju.model.RegistroErrores
import cl.duoc.kaiju.model.RegistroUiState
import cl.duoc.kaiju.model.ResultadoApi
import cl.duoc.kaiju.repository.CuentaRepository
import cl.duoc.kaiju.utils.ValidacionesCuenta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// El repository llega por el constructor ("enchufe"): en las pruebas se usa uno falso
class RegistroViewModel(
    private val repository: CuentaRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RegistroUiState())
    val state: StateFlow<RegistroUiState> = _state.asStateFlow()

    // ---------- Eventos al escribir (limpian el error del campo) ----------
    fun onNombreChanged(valor: String) {
        _state.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null, general = null)) }
    }

    fun onCorreoChanged(valor: String) {
        _state.update { it.copy(correo = valor, errores = it.errores.copy(correo = null, general = null)) }
    }

    fun onContrasenaChanged(valor: String) {
        _state.update { it.copy(contrasena = valor, errores = it.errores.copy(contrasena = null, general = null)) }
    }

    fun onConfirmacionChanged(valor: String) {
        _state.update { it.copy(confirmacion = valor, errores = it.errores.copy(confirmacion = null, general = null)) }
    }

    // ---------- Crear la cuenta ----------
    fun registrar() {
        val s = _state.value
        if (s.guardando) return // evita enviar dos veces si se toca el botón rápido

        // 1. Validar los campos (la lógica está aquí, no en la pantalla)
        val errores = RegistroErrores(
            nombre = ValidacionesCuenta.nombre(s.nombre),
            correo = ValidacionesCuenta.correo(s.correo),
            contrasena = ValidacionesCuenta.contrasena(s.contrasena),
            confirmacion = ValidacionesCuenta.confirmacion(s.contrasena, s.confirmacion)
        )
        if (errores != RegistroErrores()) {
            _state.update { it.copy(errores = errores) }
            return
        }

        // 2. Enviar al servidor
        viewModelScope.launch {
            _state.update { it.copy(guardando = true, errores = RegistroErrores()) }
            val datos = RegistroRequest(s.nombre.trim(), s.correo.trim(), s.contrasena)
            when (val resultado = repository.registrar(datos)) {
                is ResultadoApi.Exito -> _state.update { it.copy(guardando = false, registrado = true) }
                is ResultadoApi.Error -> _state.update {
                    it.copy(guardando = false, errores = RegistroErrores(general = resultado.mensaje))
                }
            }
        }
    }

    // Deja el formulario vacío (se usa al salir de la pantalla)
    fun reiniciar() {
        _state.value = RegistroUiState()
    }

    // ---------- Fábrica: arma el ViewModel real ----------
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                RegistroViewModel(CuentaRepository())
            }
        }
    }
}