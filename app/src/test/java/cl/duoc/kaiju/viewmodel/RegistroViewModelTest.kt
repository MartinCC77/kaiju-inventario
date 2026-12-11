package cl.duoc.kaiju.viewmodel

import cl.duoc.kaiju.data.remote.RegistroRequest
import cl.duoc.kaiju.data.remote.UsuarioResponse
import cl.duoc.kaiju.model.RegistroUiState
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

private val usuarioNuevo = UsuarioResponse(7, "Ana Pérez", "ana@kaiju.cl", "VENDEDOR")

// Escribe todos los campos del formulario
private fun RegistroViewModel.llenar(
    nombre: String = "Ana Pérez",
    correo: String = "ana@kaiju.cl",
    clave: String = "clave123",
    repetida: String = clave
) {
    onNombreChanged(nombre)
    onCorreoChanged(correo)
    onContrasenaChanged(clave)
    onConfirmacionChanged(repetida)
}

@OptIn(ExperimentalCoroutinesApi::class)
class RegistroViewModelTest : StringSpec({

    // viewModelScope usa el hilo principal de Android, que no existe en las pruebas
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    "con los campos vacíos muestra los errores y no consulta al servidor" {
        val repository = mockk<CuentaRepository>()
        val viewModel = RegistroViewModel(repository)

        viewModel.registrar()

        val errores = viewModel.state.value.errores
        errores.nombre shouldBe "El nombre es requerido"
        errores.correo shouldBe "El correo es requerido"
        errores.contrasena shouldBe "La contraseña es requerida"
        errores.confirmacion shouldBe "Repite la contraseña"
        coVerify(exactly = 0) { repository.registrar(any()) }
    }

    "si las contraseñas no coinciden muestra el error y no consulta al servidor" {
        val repository = mockk<CuentaRepository>()
        val viewModel = RegistroViewModel(repository)
        viewModel.llenar(repetida = "otra12345")

        viewModel.registrar()

        viewModel.state.value.errores.confirmacion shouldBe "Las contraseñas no coinciden"
        coVerify(exactly = 0) { repository.registrar(any()) }
    }

    "un registro correcto envía los datos sin espacios y queda registrado" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.registrar(any()) } returns ResultadoApi.Exito(usuarioNuevo)
        val viewModel = RegistroViewModel(repository)
        viewModel.llenar(nombre = "  Ana Pérez ", correo = " ana@kaiju.cl ")

        viewModel.registrar()

        viewModel.state.value.registrado shouldBe true
        viewModel.state.value.guardando shouldBe false
        coVerify(exactly = 1) {
            repository.registrar(RegistroRequest("Ana Pérez", "ana@kaiju.cl", "clave123"))
        }
    }

    "si el correo ya existe muestra el mensaje del servidor y no queda registrado" {
        val repository = mockk<CuentaRepository>()
        coEvery { repository.registrar(any()) } returns
                ResultadoApi.Error("Ya existe un usuario con ese correo")
        val viewModel = RegistroViewModel(repository)
        viewModel.llenar()

        viewModel.registrar()

        viewModel.state.value.errores.general shouldBe "Ya existe un usuario con ese correo"
        viewModel.state.value.registrado shouldBe false
        viewModel.state.value.guardando shouldBe false
    }

    "al escribir en un campo desaparece su error" {
        val repository = mockk<CuentaRepository>()
        val viewModel = RegistroViewModel(repository)
        viewModel.registrar()
        viewModel.state.value.errores.nombre shouldBe "El nombre es requerido"

        viewModel.onNombreChanged("A")

        viewModel.state.value.errores.nombre shouldBe null
    }

    "reiniciar deja el formulario vacío" {
        val repository = mockk<CuentaRepository>()
        val viewModel = RegistroViewModel(repository)
        viewModel.llenar()

        viewModel.reiniciar()

        viewModel.state.value shouldBe RegistroUiState()
    }
})