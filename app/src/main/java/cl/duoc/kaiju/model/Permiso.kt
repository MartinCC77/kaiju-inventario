package cl.duoc.kaiju.model

// Cosas que un usuario puede hacer en la app. Cada rol tiene su propio conjunto.
enum class Permiso {
    VER_PRODUCTOS,
    GESTIONAR_PRODUCTOS,
    GESTIONAR_MOVIMIENTOS,
    GESTIONAR_VENTAS,
    VER_RESUMEN,
    GESTIONAR_USUARIOS,
    VER_PERFIL
}