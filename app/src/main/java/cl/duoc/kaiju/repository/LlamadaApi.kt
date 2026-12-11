package cl.duoc.kaiju.repository

import cl.duoc.kaiju.data.remote.ErrorApi
import cl.duoc.kaiju.model.ResultadoApi
import com.google.gson.Gson
import retrofit2.Response

// Ejecuta una petición al backend y la convierte en Exito o Error.
// Es la misma idea que usa UsuarioRepository, en un solo lugar para reutilizarla.
@Suppress("UNCHECKED_CAST")
internal suspend fun <T> llamarApi(peticion: suspend () -> Response<T>): ResultadoApi<T> {
    return try {
        val respuesta = peticion()
        if (respuesta.isSuccessful) {
            ResultadoApi.Exito(respuesta.body() as T)
        } else {
            ResultadoApi.Error(leerMensajeDeError(respuesta))
        }
    } catch (e: Exception) {
        // Sin internet, servidor apagado o tiempo de espera agotado
        ResultadoApi.Error("No se pudo conectar con el servidor")
    }
}

// El servidor responde los errores como {"mensaje": "..."}
private fun leerMensajeDeError(respuesta: Response<*>): String {
    return try {
        val cuerpo = respuesta.errorBody()?.string()
        Gson().fromJson(cuerpo, ErrorApi::class.java)?.mensaje
            ?: "Error del servidor (${respuesta.code()})"
    } catch (e: Exception) {
        "Error del servidor (${respuesta.code()})"
    }
}