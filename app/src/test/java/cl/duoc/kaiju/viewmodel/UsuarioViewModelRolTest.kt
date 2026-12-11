package cl.duoc.kaiju.viewmodel

import cl.duoc.kaiju.data.remote.UsuarioResponse
import cl.duoc.kaiju.model.ResultadoApi
import cl.duoc.kaiju.repository.UsuarioRepository
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class UsuarioViewModelRolTest : StringSpec({

    // viewModelScope usa el hilo principal de Android, que no existe en las pruebas
    beforeTest { Dispatchers.setMain(UnconfinedTestDispatcher()) }
    afterTest { Dispatchers.resetMain() }

    // El ViewModel carga la lista al crearse, por eso el repository falso responde una lista vacía
    fun crearViewModel(): UsuarioViewModel {
        val repository = mockk<UsuarioRepository>()
        coEvery { repository.listar() } returns ResultadoApi.Exito(emptyList<UsuarioResponse>())
        return UsuarioViewModel(repository)
    }

    "un usuario nuevo parte con el rol Vendedor" {
        val viewModel = crearViewModel()

        viewModel.abrirFormularioNuevo()

        viewModel.state.value.rol shouldBe "VENDEDOR"
    }

    "al editar un usuario se conserva su rol" {
        val viewModel = crearViewModel()

        viewModel.abrirFormularioEditar(UsuarioResponse(2, "Ana", "ana@kaiju.cl", "SUPERVISOR"))

        viewModel.state.value.rol shouldBe "SUPERVISOR"
    }

    "al editar un usuario con el rol antiguo USUARIO se muestra como Vendedor" {
        val viewModel = crearViewModel()

        viewModel.abrirFormularioEditar(UsuarioResponse(3, "Luis", "luis@kaiju.cl", "USUARIO"))

        viewModel.state.value.rol shouldBe "VENDEDOR"
    }

    "se puede cambiar el rol en el formulario" {
        val viewModel = crearViewModel()
        viewModel.abrirFormularioNuevo()

        viewModel.onRolChanged("BODEGUERO")

        viewModel.state.value.rol shouldBe "BODEGUERO"
    }
})