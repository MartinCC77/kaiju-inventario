package cl.duoc.kaiju.repository

import cl.duoc.kaiju.data.remote.ApiService
import cl.duoc.kaiju.data.remote.LoginRequest
import cl.duoc.kaiju.data.remote.UsuarioResponse
import cl.duoc.kaiju.model.ResultadoLogin
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import java.io.IOException
import retrofit2.Response

private val usuarioDePrueba = UsuarioResponse(1, "Administrador", "admin@kaiju.cl", "ADMIN")

// Respuesta falsa del servidor, con el código HTTP indicado y (si salió bien) el usuario
private fun respuestaDeLogin(
    exitosa: Boolean,
    codigo: Int,
    usuario: UsuarioResponse? = null
): Response<UsuarioResponse> {
    val respuesta = mockk<Response<UsuarioResponse>>()
    every { respuesta.isSuccessful } returns exitosa
    every { respuesta.code() } returns codigo
    every { respuesta.body() } returns usuario
    return respuesta
}

class AuthRepositoryTest : StringSpec({

    "un login aceptado por el servidor devuelve Correcto con el usuario y su rol" {
        val api = mockk<ApiService>()
        coEvery { api.iniciarSesion(any()) } returns respuestaDeLogin(true, 200, usuarioDePrueba)

        val resultado = AuthRepository(api).iniciarSesion("admin@kaiju.cl", "kaiju123")

        resultado shouldBe ResultadoLogin.Correcto(usuarioDePrueba)
    }

    "un login aceptado pero sin datos del usuario devuelve SinConexion" {
        val api = mockk<ApiService>()
        coEvery { api.iniciarSesion(any()) } returns respuestaDeLogin(true, 200, null)

        val resultado = AuthRepository(api).iniciarSesion("admin@kaiju.cl", "kaiju123")

        resultado shouldBe ResultadoLogin.SinConexion
    }

    "un error 401 devuelve CredencialesInvalidas" {
        val api = mockk<ApiService>()
        coEvery { api.iniciarSesion(any()) } returns respuestaDeLogin(false, 401)

        val resultado = AuthRepository(api).iniciarSesion("admin@kaiju.cl", "otraclave")

        resultado shouldBe ResultadoLogin.CredencialesInvalidas
    }

    "otro error del servidor devuelve SinConexion" {
        val api = mockk<ApiService>()
        coEvery { api.iniciarSesion(any()) } returns respuestaDeLogin(false, 500)

        val resultado = AuthRepository(api).iniciarSesion("admin@kaiju.cl", "kaiju123")

        resultado shouldBe ResultadoLogin.SinConexion
    }

    "si no hay red devuelve SinConexion sin cerrar la app" {
        val api = mockk<ApiService>()
        coEvery { api.iniciarSesion(any()) } throws IOException("sin red")

        val resultado = AuthRepository(api).iniciarSesion("admin@kaiju.cl", "kaiju123")

        resultado shouldBe ResultadoLogin.SinConexion
    }

    "envía al servidor el correo y la contraseña tal como se escribieron" {
        val api = mockk<ApiService>()
        coEvery { api.iniciarSesion(any()) } returns respuestaDeLogin(true, 200, usuarioDePrueba)

        AuthRepository(api).iniciarSesion("admin@kaiju.cl", "kaiju123")

        coVerify(exactly = 1) { api.iniciarSesion(LoginRequest("admin@kaiju.cl", "kaiju123")) }
    }
})