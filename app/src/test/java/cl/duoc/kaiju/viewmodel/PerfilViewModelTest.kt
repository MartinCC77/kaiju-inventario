package cl.duoc.kaiju.viewmodel

import cl.duoc.kaiju.data.remote.PerfilRequest
import cl.duoc.kaiju.data.remote.UsuarioResponse
import cl.duoc.kaiju.model.ResultadoApi
import cl.duoc.kaiju.repository.CuentaRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

private val usuarioDeLaSesion = UsuarioResponse(3, "Luis Soto", "luis@kaiju.cl", "BODEGUERO")

@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModelTest : StringSpec({

    // viewModelScope usa el hilo principal de Android, que no existe en las pruebas
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "el formulario parte con los datos del usuario de la sesión" {
        val viewModel = PerfilViewModel(mockk<CuentaRepository>(), usuarioDeLaSesion) { }

        viewModel.state.value.nombre shouldBe "Luis Soto"
        viewModel.state.value.correo shouldBe "luis@kaiju.cl"
    }

    "un nombre vacío muestra el error y no consulta al servidor" {
        val repository = mockk<CuentaRepository>()
        val viewModel = PerfilViewModel(repository, usuarioDeLaSesion) { }
        viewModel.onNombreChanged("")

        viewModel.guardar()

        viewModel.state.value.errores.nombre shouldBe "El nombre es requerido"
        coVerify(exactly = 0) { repository.actualizarPerfil(any(), any()) }
    }

    "cambiar solo el nombre no envía contraseñas y actualiza la sesión" {
        val repository = mockk<CuentaRepository>()
        val actualizado = usuarioDeLaSesion.copy(nombre = "Luis Soto Rojas")
        coEvery { repository.actualizarPerfil(any(), any()) } returns ResultadoApi.Exito(actualizado)
        var guardadoEnSesion: UsuarioResponse? = null
        val viewModel = PerfilViewModel(repository, usuarioDeLaSesion) { guardadoEnSesion = it }
        viewModel.onNombreChanged("Luis Soto Rojas")

        viewModel.guardar()

        coVerify(exactly = 1) {
            repository.actualizarPerfil(3, PerfilRequest("Luis Soto Rojas", "luis@kaiju.cl", null, null))
        }
        guardadoEnSesion shouldBe actualizado
        viewModel.state.value.mensajeExito shouldBe "Perfil actualizado"
    }

    "cambiar la contraseña sin escribir la actual muestra el error" {
        val repository = mockk<CuentaRepository>()
        val viewModel = PerfilViewModel(repository, usuarioDeLaSesion) { }
        viewModel.onContrasenaNuevaChanged("nueva1234")
        viewModel.onConfirmacionChanged("nueva1234")

        viewModel.guardar()

        viewModel.state.value.errores.contrasenaActual shouldBe "Escribe tu contraseña actual"
        coVerify(exactly = 0) { repository.actualizarPerfil(any(), any()) }
    }

    "una contraseña nueva muy corta muestra el error" {
        val repository = mockk<CuentaRepository>()
        val viewModel = PerfilViewModel(repository, usuarioDeLaSesion) { }
        viewModel.onContrasenaActualChanged("clave123")
        viewModel.onContrasenaNuevaChanged("abc")
        viewModel.onConfirmacionChanged("abc")

        viewModel.guardar()

        viewModel.state.value.errores.contrasenaNueva shouldBe "Debe tener al menos 6 caracteres"
        coVerify(exactly = 0) { repository.actualizarPerfil(any(), any()) }
    }

    "si la repetición no coincide muestra el error" {
        val repository = mockk<CuentaRepository>()
        val viewModel = PerfilViewModel(repository, usuarioDeLaSesion) { }
        viewModel.onContrasenaActualChanged("clave123")
        viewModel.onContrasenaNuevaChanged("nueva1234")
        viewModel.onConfirmacionChanged("nueva9999")

        viewModel.guardar()

        viewModel.state.value.errores.confirmacion shouldBe "Las contraseñas no coinciden"
    }

    "cambiar la contraseña envía la actual y la nueva, y limpia los campos" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.actualizarPerfil(any(), any()) } returns ResultadoApi.Exito(usuarioDeLaSesion)
        val viewModel = PerfilViewModel(repository, usuarioDeLaSesion) { }
        viewModel.onContrasenaActualChanged("clave123")
        viewModel.onContrasenaNuevaChanged("nueva1234")
        viewModel.onConfirmacionChanged("nueva1234")

        viewModel.guardar()

        coVerify(exactly = 1) {
            repository.actualizarPerfil(
                3, PerfilRequest("Luis Soto", "luis@kaiju.cl", "clave123", "nueva1234")
            )
        }
        viewModel.state.value.contrasenaActual shouldBe ""
        viewModel.state.value.contrasenaNueva shouldBe ""
        viewModel.state.value.confirmacion shouldBe ""
    }

    "si el servidor rechaza la contraseña actual muestra el error y no toca la sesión" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.actualizarPerfil(any(), any()) } returns
                ResultadoApi.Error("La contraseña actual es incorrecta")
        var sesionTocada = false
        val viewModel = PerfilViewModel(repository, usuarioDeLaSesion) { sesionTocada = true }
        viewModel.onContrasenaActualChanged("equivocada")
        viewModel.onContrasenaNuevaChanged("nueva1234")
        viewModel.onConfirmacionChanged("nueva1234")

        viewModel.guardar()

        viewModel.state.value.errores.general shouldBe "La contraseña actual es incorrecta"
        sesionTocada shouldBe false
    }

    "sin usuario en la sesión guardar no hace nada" {
        val repository = mockk<CuentaRepository>()
        val viewModel = PerfilViewModel(repository, null) { }

        viewModel.guardar()

        coVerify(exactly = 0) { repository.actualizarPerfil(any(), any()) }
    }
})