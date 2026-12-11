package cl.duoc.kaiju.repository

import cl.duoc.kaiju.data.remote.ApiService
import cl.duoc.kaiju.data.remote.MensajeResponse
import cl.duoc.kaiju.data.remote.PerfilRequest
import cl.duoc.kaiju.data.remote.RecuperarConfirmarRequest
import cl.duoc.kaiju.data.remote.RecuperarSolicitudRequest
import cl.duoc.kaiju.data.remote.RecuperarSolicitudResponse
import cl.duoc.kaiju.data.remote.RegistroRequest
import cl.duoc.kaiju.data.remote.UsuarioResponse
import cl.duoc.kaiju.model.ResultadoApi
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import java.io.IOException
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

private val usuarioNuevo = UsuarioResponse(5, "Ana", "ana@kaiju.cl", "VENDEDOR")

// Respuesta de error del servidor, con el cuerpo {"mensaje": "..."}
private fun <T> errorDelServidor(codigo: Int, mensaje: String): Response<T> =
    Response.error(codigo, """{"mensaje":"$mensaje"}""".toResponseBody("application/json".toMediaType()))

class CuentaRepositoryTest : StringSpec({

    "registrar con éxito devuelve el usuario creado" {
        val api = mockk<ApiService>()
        coEvery { api.registrarse(any()) } returns Response.success(usuarioNuevo)

        val resultado = CuentaRepository(api).registrar(RegistroRequest("Ana", "ana@kaiju.cl", "clave123"))

        resultado shouldBe ResultadoApi.Exito(usuarioNuevo)
    }

    "registrar con un correo repetido devuelve el mensaje del servidor" {
        val api = mockk<ApiService>()
        coEvery { api.registrarse(any()) } returns
                errorDelServidor<UsuarioResponse>(409, "Ya existe un usuario con ese correo")

        val resultado = CuentaRepository(api).registrar(RegistroRequest("Ana", "ana@kaiju.cl", "clave123"))

        resultado shouldBe ResultadoApi.Error("Ya existe un usuario con ese correo")
    }

    "si no hay red devuelve el aviso de conexión sin cerrar la app" {
        val api = mockk<ApiService>()
        coEvery { api.registrarse(any()) } throws IOException("sin red")

        val resultado = CuentaRepository(api).registrar(RegistroRequest("Ana", "ana@kaiju.cl", "clave123"))

        resultado shouldBe ResultadoApi.Error("No se pudo conectar con el servidor")
    }

    "solicitar la recuperación devuelve el código de demostración" {
        val api = mockk<ApiService>()
        val respuesta = RecuperarSolicitudResponse("Código generado", "123456")
        coEvery { api.solicitarRecuperacion(any()) } returns Response.success(respuesta)

        val resultado = CuentaRepository(api).solicitarRecuperacion("ana@kaiju.cl")

        resultado shouldBe ResultadoApi.Exito(respuesta)
        coVerify(exactly = 1) { api.solicitarRecuperacion(RecuperarSolicitudRequest("ana@kaiju.cl")) }
    }

    "confirmar con un código inválido devuelve el error del servidor" {
        val api = mockk<ApiService>()
        coEvery { api.confirmarRecuperacion(any()) } returns
                errorDelServidor<MensajeResponse>(400, "Código inválido o vencido")

        val resultado = CuentaRepository(api).confirmarRecuperacion(
            RecuperarConfirmarRequest("ana@kaiju.cl", "000000", "nueva1234")
        )

        resultado shouldBe ResultadoApi.Error("Código inválido o vencido")
    }

    "actualizar el perfil envía el id y los datos" {
        val api = mockk<ApiService>()
        val datos = PerfilRequest("Ana Pérez", "ana@kaiju.cl")
        coEvery { api.actualizarPerfil(any(), any()) } returns Response.success(usuarioNuevo)

        val resultado = CuentaRepository(api).actualizarPerfil(5, datos)

        resultado shouldBe ResultadoApi.Exito(usuarioNuevo)
        coVerify(exactly = 1) { api.actualizarPerfil(5, datos) }
    }
})