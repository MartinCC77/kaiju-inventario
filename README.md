# Kaiju Inventario

Aplicación Android para la **gestión y trazabilidad de inventario** de la empresa ficticia **Kaiju**. Proyecto académico (MVP) con **datos ficticios**: no se usan datos ni credenciales reales.

- **Asignatura:** DSY1105 Desarrollo de Aplicaciones Móviles, sección DSY1105-005D
- **Institución:** Duoc UC, CITT San Bernardo
- **Grupo:** 8
- **Paquete:** `cl.duoc.kaiju`

## 1. Nombre del proyecto

**Kaiju Inventario**

Código fuente de la app móvil y del microservicio:

| Repositorio | Contenido |
| --- | --- |
| [kaiju-inventario](https://github.com/MartinCC77/kaiju-inventario) | App móvil (este repositorio) |
| [usuarios-api](https://github.com/MartinCC77/usuarios-api) | Microservicio de usuarios, cuentas y login (Spring Boot + MySQL) |

## 2. Integrantes

| Integrantes del Grupo 8 |
| --- |
| Martin Cortes |
| Christian Montecinos |
| Gabriel Fuentes |

**Planificación del equipo (Trello):** [https://trello.com/invite/b/6b03691635d3801f38de7de7/ATTI3a1f8e6c111b2879966f20b47fb3c95b45CA7F2F/kaiju-inventario-g8](https://trello.com/invite/b/6b03691635d3801f38de7de7/ATTI3a1f8e6c111b2879966f20b47fb3c95b45CA7F2F/kaiju-inventario-g8)

### Evidencia de trabajo colaborativo (commits por persona)

Los commits se pueden ver en la pestaña **Commits** de GitHub, en **Insights → Contributors** o con `git shortlog -sn`. Resumen de este repositorio:


## 3. Funcionalidades

- **Login conectado al microservicio:** valida correo y contraseña contra el backend (`/api/auth/login`). Muestra errores de credenciales y de conexión sin cerrar la app. Al entrar, la app guarda quién inició sesión y con qué rol.
- **Registro de usuarios:** formulario validado (nombre, correo, contraseña y repetición). Las cuentas nuevas se crean siempre con el rol **Vendedor**.
- **Recuperación de contraseña:** en dos pasos (pedir un código y escribir el código con la contraseña nueva). El código vale 10 minutos y sirve una sola vez. **Modo demostración:** como no hay servicio de correo, el código se muestra en pantalla; en un sistema real llegaría por email.
- **Perfil:** el usuario modifica su nombre, su correo y, opcionalmente, su contraseña (pide la actual). No puede cambiar su propio rol.
- **4 roles con privilegios diferenciados:** Administrador, Supervisor, Bodeguero y Vendedor. Cada rol ve solo las secciones que le corresponden (tabla más abajo).
- **Gestión de usuarios (CRUD completo):** listar, crear, editar y eliminar usuarios desde la pestaña *Usuarios* (solo Administrador), con selector de rol, validaciones y confirmación antes de eliminar.
- **Productos:** formulario validado (código único, precio mayor a 0, stock y mínimo enteros no negativos), lista con aviso de stock bajo y eliminación.
- **Movimientos:** entradas, salidas y ajustes. La salida no puede dejar el stock negativo y el ajuste exige un motivo. Historial con trazabilidad.
- **Ventas:** descuenta stock, guarda la venta y registra una salida con motivo "Venta", todo en una transacción de Room.
- **Resumen:** total vendido, productos más y menos vendidos y ventas por categoría, con barras animadas.
- **API externa:** la pestaña *Resumen* muestra el dólar, el euro, la UF y la UTM (mindicador.cl) y convierte el total vendido a dólares. Si el servicio externo falla, solo esa tarjeta muestra un aviso.
- **Recurso nativo 1, cámara:** escáner de códigos QR y de barras con CameraX y ML Kit. Pide el permiso en tiempo de ejecución, explica qué pasa si se rechaza y ofrece abrir los ajustes de la app.
- **Recurso nativo 2, notificaciones:** aviso de stock bajo (permiso `POST_NOTIFICATIONS`).
- **Recurso nativo 3, vibrador:** vibración corta al leer un código con el escáner.
- **Animaciones:** cambio entre pantallas y pestañas, barras animadas, sacudida de campos con error, pulso del aviso de stock bajo y animación de listas.
- **Identidad visual propia:** paleta de colores de Kaiju (verde oscuro con acento naranja, sin colores dinámicos del sistema), ícono de la app, logo en el login y nombre "Kaiju Inventario".

### Roles y secciones visibles

| Sección | Administrador | Supervisor | Bodeguero | Vendedor |
| --- | :---: | :---: | :---: | :---: |
| Productos | Sí | Sí | Sí | Sí |
| Movimientos | Sí | Sí | Sí | No |
| Ventas | Sí | Sí | No | Sí |
| Resumen | Sí | Sí | No | No |
| Usuarios | Sí | No | No | No |
| Perfil | Sí | Sí | Sí | Sí |

El rol se define con una jerarquía de clases (`Rol` y sus cuatro roles hijos), donde cada rol declara sus propios permisos.

### Arquitectura

Patrón **MVVM con Repository**. Cada ViewModel recibe sus dependencias por el constructor, lo que permite probarlos con repositories falsos.

```
app/src/main/java/cl/duoc/kaiju/
├── data/
│   ├── local/        Room: AppDatabase, dao, entity
│   └── remote/       Retrofit: ApiService, RetrofitInstance, API externa y modelos
├── model/            Estados de pantalla, resultados, Rol y Permiso
├── repository/       Acceso a datos (Room y red)
├── ui/               screen, components, navigation, theme
├── utils/            Validaciones, sesión y notificaciones
└── viewmodel/        Lógica de cada pantalla (StateFlow)
```

### Tecnología

| Componente | Versión |
| --- | --- |
| Kotlin / Jetpack Compose (Material 3) | 2.4.21 / BOM 2026.09.00 |
| Android Gradle Plugin / Gradle | 9.4.1 / 9.6.0 |
| minSdk / compileSdk | 30 / 37 |
| Room (SQLite) | 2.8.5 |
| Retrofit + Gson | 3.0.0 |
| CameraX / ML Kit Barcode | 1.4.1 / 17.3.0 |
| Pruebas: Kotest / MockK / coroutines-test | 6.2.6 / 1.14.11 / 1.11.0 |

### Almacenamiento local y externo

| Almacenamiento | Qué guarda | Por qué |
| --- | --- | --- |
| **Local: Room (SQLite) en el celular** | Productos, movimientos y ventas | El inventario se usa a diario y debe funcionar rápido y sin depender de la red |
| **Externo: MySQL en AWS (microservicio)** | Usuarios, roles y contraseñas cifradas | La identidad de las personas debe estar en un lugar central y seguro, no en cada celular |

La app nunca se conecta directo a MySQL: siempre pasa por el microservicio.

## 4. Endpoints utilizados

### Microservicio propio: `usuarios-api` (Spring Boot + MySQL)

Servidor desplegado en AWS EC2. **URL base:** `http://52.45.85.64:8081`

| Método | Endpoint | Descripción | Respuestas |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | Inicia sesión. Cuerpo: `{"correo": "...", "contrasena": "..."}` | 200 con el usuario, 401 credenciales incorrectas, 400 datos vacíos |
| GET | `/api/usuarios` | Lista todos los usuarios | 200 |
| GET | `/api/usuarios/{id}` | Obtiene un usuario | 200, 404 |
| POST | `/api/usuarios` | Crea un usuario. Cuerpo: `nombre`, `correo`, `contrasena`, `rol` | 201, 400, 409 correo repetido |
| PUT | `/api/usuarios/{id}` | Modifica un usuario (contraseña y rol opcionales) | 200, 400, 404, 409 |
| DELETE | `/api/usuarios/{id}` | Elimina un usuario | 204, 404 |
| POST | `/api/cuenta/registro` | Crea una cuenta propia con rol VENDEDOR. Cuerpo: `nombre`, `correo`, `contrasena` | 201, 400, 409 |
| POST | `/api/cuenta/recuperacion/solicitar` | Genera un código de 6 dígitos válido por 10 minutos (en modo demostración lo devuelve en `codigoDemo`). Cuerpo: `correo` | 200, 404, 400 |
| POST | `/api/cuenta/recuperacion/confirmar` | Cambia la contraseña con el código. Cuerpo: `correo`, `codigo`, `nuevaContrasena` | 200, 400 |
| PUT | `/api/cuenta/perfil/{id}` | Modifica nombre y correo; la contraseña solo si se envía la actual. No cambia el rol | 200, 400, 404, 409 |

Roles válidos: `ADMIN`, `SUPERVISOR`, `BODEGUERO` y `VENDEDOR`. Las contraseñas y los códigos de recuperación se guardan cifrados con BCrypt y nunca se devuelven en las respuestas. Los errores se responden como `{"mensaje": "..."}`.

### API externa: mindicador.cl

| Método | Endpoint | Uso en la app |
| --- | --- | --- |
| GET | `https://mindicador.cl/api` | Dólar, euro, UF y UTM en la pestaña *Resumen* |

## 5. Pasos para ejecutar

### Requisitos

- Android Studio reciente (compatible con Android Gradle Plugin 9.4)
- Dispositivo o emulador con **Android 11 o superior** (API 30)
- Conexión a internet (login y API externa)

### Ejecución

1. Clonar el repositorio:

   ```
   git clone https://github.com/MartinCC77/kaiju-inventario.git
   ```

2. Abrir la carpeta en Android Studio y esperar a que Gradle sincronice.
3. Seleccionar un dispositivo y presionar **Run**.
4. Iniciar sesión con el usuario de prueba (ficticio): **`admin@kaiju.cl`** / **`kaiju123`**. También se puede crear una cuenta desde "¿No tienes cuenta? Regístrate".

El backend ya está desplegado en AWS, por lo que no hace falta ejecutarlo para probar la app. Si se quiere usar un backend local, la instrucción está en el README de [usuarios-api](https://github.com/MartinCC77/usuarios-api) y hay que cambiar la constante `BASE_URL` de `data/remote/RetrofitInstance.kt` (en el emulador, `http://10.0.2.2:8080/`; el servidor de AWS usa `http://52.45.85.64:8081/`).

### Instalar el APK firmado

```
adb install -r entrega/kaiju-inventario.apk
```

### Pruebas unitarias

```
./gradlew testDebugUnitTest
./gradlew createDebugUnitTestCoverageReport
```

El proyecto tiene 166 pruebas unitarias (Kotest + MockK). El informe de cobertura queda en `app/build/reports/coverage/test/debug/index.html`.

Cobertura de la lógica de negocio (instrucciones cubiertas por las pruebas unitarias):

| Paquete | Cobertura |
| --- | --- |
| `viewmodel` | 93% |
| `repository` | 83% |
| `model` | 98% |

El total del proyecto es menor porque incluye las pantallas de Compose y el código que genera Room, que no son lógica de negocio.

[![Informe de cobertura](https://github.com/MartinCC77/kaiju-inventario/raw/main/docs/cobertura.png)](https://github.com/MartinCC77/kaiju-inventario/blob/main/docs/cobertura.png)

## 6. APK firmado y llave (.jks)

| Elemento | Ubicación |
| --- | --- |
| APK firmado | `entrega/kaiju-inventario.apk` |
| Llave de firma | `app/kaiju-release.jks` (alias `kaiju`) |
| Configuración de la firma | bloque `signingConfigs` de `app/build.gradle.kts` |

La llave es de uso **exclusivamente académico**: se publica en el repositorio solo porque la evaluación lo exige. No debe usarse para una aplicación real.

Verificación de la firma:

```
apksigner verify --verbose --print-certs entrega/kaiju-inventario.apk
```

[![APK firmado verificado con apksigner](https://github.com/MartinCC77/kaiju-inventario/raw/main/docs/apk-firmado.png)](https://github.com/MartinCC77/kaiju-inventario/blob/main/docs/apk-firmado.png)

[![Llave .jks](https://github.com/MartinCC77/kaiju-inventario/raw/main/docs/llave-jks.png)](https://github.com/MartinCC77/kaiju-inventario/blob/main/docs/llave-jks.png)

## Limitaciones conocidas y mejoras pendientes

- El backend no usa token (JWT): los roles se aplican en la app, pero el servidor no verifica quién hace cada petición.
- La recuperación de contraseña funciona en modo demostración: el código se muestra en pantalla porque no hay servicio de correo.
- La comunicación es por `http`; para producción debería usarse `https`.
- La optimización R8 del APK de release está desactivada porque provocaba un cierre al abrir la app (`IllegalAccessError`).
- No hay edición de productos ni diseño especial para tabletas.
- La sesión no se guarda al cerrar la app.