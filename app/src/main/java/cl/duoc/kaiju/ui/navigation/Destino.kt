package cl.duoc.kaiju.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.ui.graphics.vector.ImageVector
import cl.duoc.kaiju.model.Permiso
import cl.duoc.kaiju.model.Rol

// Cada pestaña indica qué permiso hace falta para verla
enum class Destino(val titulo: String, val icono: ImageVector, val permiso: Permiso) {
    PRODUCTOS("Productos", Icons.Filled.Inventory2, Permiso.VER_PRODUCTOS),
    MOVIMIENTOS("Movimientos", Icons.Filled.SwapVert, Permiso.GESTIONAR_MOVIMIENTOS),
    VENTAS("Ventas", Icons.Filled.ShoppingCart, Permiso.GESTIONAR_VENTAS),
    RESUMEN("Resumen", Icons.Filled.BarChart, Permiso.VER_RESUMEN),
    USUARIOS("Usuarios", Icons.Filled.People, Permiso.GESTIONAR_USUARIOS),
    PERFIL("Perfil", Icons.Filled.AccountCircle, Permiso.VER_PERFIL);

    companion object {
        // Las pestañas que un rol puede ver
        fun para(rol: Rol): List<Destino> = entries.filter { rol.puede(it.permiso) }
    }
}