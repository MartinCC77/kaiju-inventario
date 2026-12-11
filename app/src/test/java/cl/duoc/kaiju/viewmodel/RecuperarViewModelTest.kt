package cl.duoc.kaiju.viewmodel

import cl.duoc.kaiju.data.remote.MensajeResponse
import cl.duoc.kaiju.data.remote.RecuperarConfirmarRequest
import cl.duoc.kaiju.data.remote.RecuperarSolicitudResponse
import cl.duoc.kaiju.model.RecuperarUiState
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

private val respuestaDeCodigo = RecuperarSolicitudResponse("Código generado", "123456")

// Deja el ViewModel en el paso 2 (con el código ya pedido)
private fun RecuperarViewModel.llegarAlPaso2() {
    onCorreoChanged("ana@kaiju.cl")
    solicitarCodigo()
}

@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarViewModelTest : StringSpec({

    // viewModelScope usa el hilo principal de Android, que no existe en las pruebas
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "pedir el código con el correo vacío muestra el error y no consulta al servidor" {
        val repository = mockk<CuentaRepository>()
        val viewModel = RecuperarViewModel(repository)

        viewModel.solicitarCodigo()

        viewModel.state.value.errores.correo shouldBe "El correo es requerido"
        coVerify(exactly = 0) { repository.solicitarRecuperacion(any()) }
    }

    "pedir el código con éxito pasa al paso 2 y guarda el código de demostración" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.solicitarRecuperacion("ana@kaiju.cl") } returns
                ResultadoApi.Exito(respuestaDeCodigo)
        val viewModel = RecuperarViewModel(repository)

        viewModel.llegarAlPaso2()

        viewModel.state.value.paso shouldBe 2
        viewModel.state.value.codigoDemo shouldBe "123456"
    }

    "si el correo no existe muestra el error y se queda en el paso 1" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.solicitarRecuperacion(any()) } returns
                ResultadoApi.Error("No existe un usuario con ese correo")
        val viewModel = RecuperarViewModel(repository)

        viewModel.llegarAlPaso2()

        viewModel.state.value.paso shouldBe 1
        viewModel.state.value.errores.general shouldBe "No existe un usuario con ese correo"
    }

    "confirmar con los campos vacíos muestra los errores y no consulta al servidor" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.solicitarRecuperacion(any()) } returns ResultadoApi.Exito(respuestaDeCodigo)
        val viewModel = RecuperarViewModel(repository)
        viewModel.llegarAlPaso2()

        viewModel.confirmar()

        val errores = viewModel.state.value.errores
        errores.codigo shouldBe "El código es requerido"
        errores.contrasena shouldBe "La contraseña es requerida"
        errores.confirmacion shouldBe "Repite la contraseña"
        coVerify(exactly = 0) { repository.confirmarRecuperacion(any()) }
    }

    "confirmar con los datos correctos cambia la contraseña y termina" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.solicitarRecuperacion(any()) } returns ResultadoApi.Exito(respuestaDeCodigo)
        coEvery { repository.confirmarRecuperacion(any()) } returns
                ResultadoApi.Exito(MensajeResponse("Contraseña actualizada"))
        val viewModel = RecuperarViewModel(repository)
        viewModel.llegarAlPaso2()
        viewModel.onCodigoChanged("123456")
        viewModel.onContrasenaChanged("nueva1234")
        viewModel.onConfirmacionChanged("nueva1234")

        viewModel.confirmar()

        viewModel.state.value.completado shouldBe true
        coVerify(exactly = 1) {
            repository.confirmarRecuperacion(
                RecuperarConfirmarRequest("ana@kaiju.cl", "123456", "nueva1234")
            )
        }
    }

    "un código inválido muestra el error del servidor y no termina" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.solicitarRecuperacion(any()) } returns ResultadoApi.Exito(respuestaDeCodigo)
        coEvery { repository.confirmarRecuperacion(any()) } returns
                ResultadoApi.Error("Código inválido o vencido")
        val viewModel = RecuperarViewModel(repository)
        viewModel.llegarAlPaso2()
        viewModel.onCodigoChanged("000000")
        viewModel.onContrasenaChanged("nueva1234")
        viewModel.onConfirmacionChanged("nueva1234")

        viewModel.confirmar()

        viewModel.state.value.errores.general shouldBe "Código inválido o vencido"
        viewModel.state.value.completado shouldBe false
    }

    "usar otro correo vuelve al paso 1 y borra el código" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.solicitarRecuperacion(any()) } returns ResultadoApi.Exito(respuestaDeCodigo)
        val viewModel = RecuperarViewModel(repository)
        viewModel.llegarAlPaso2()

        viewModel.cambiarCorreo()

        viewModel.state.value.paso shouldBe 1
        viewModel.state.value.codigoDemo shouldBe null
    }

    "reiniciar deja todo vacío" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.solicitarRecuperacion(any()) } returns ResultadoApi.Exito(respuestaDeCodigo)
        val viewModel = RecuperarViewModel(repository)
        viewModel.llegarAlPaso2()

        viewModel.reiniciar()

        viewModel.state.value shouldBe RecuperarUiState()
    }
})