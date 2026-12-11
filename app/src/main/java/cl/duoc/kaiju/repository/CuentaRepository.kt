package cl.duoc.kaiju.repository

import cl.duoc.kaiju.data.remote.ApiService
import cl.duoc.kaiju.data.remote.MensajeResponse
import cl.duoc.kaiju.data.remote.PerfilRequest
import cl.duoc.kaiju.data.remote.RecuperarConfirmarRequest
import cl.duoc.kaiju.data.remote.RecuperarSolicitudRequest
import cl.duoc.kaiju.data.remote.RecuperarSolicitudResponse
import cl.duoc.kaiju.data.remote.RegistroRequest
import cl.duoc.kaiju.data.remote.RetrofitInstance
import cl.duoc.kaiju.data.remote.UsuarioResponse
import cl.duoc.kaiju.model.ResultadoApi

// Operaciones de la cuenta propia. El ApiService llega por el constructor ("enchufe"):
// en las pruebas se reemplaza por uno falso.
class CuentaRepository(private val api: ApiService = RetrofitInstance.api) {

    suspend fun registrar(datos: RegistroRequest): ResultadoApi<UsuarioResponse> =
        llamarApi { api.registrarse(datos) }

    suspend fun solicitarRecuperacion(correo: String): ResultadoApi<RecuperarSolicitudResponse> =
        llamarApi { api.solicitarRecuperacion(RecuperarSolicitudRequest(correo)) }

    suspend fun confirmarRecuperacion(datos: RecuperarConfirmarRequest): ResultadoApi<MensajeResponse> =
        llamarApi { api.confirmarRecuperacion(datos) }

    suspend fun actualizarPerfil(id: Long, datos: PerfilRequest): ResultadoApi<UsuarioResponse> =
        llamarApi { api.actualizarPerfil(id, datos) }
}