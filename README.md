# Museo de los Museos

Examen Final Transversal de **DSY1105**, Desarrollo de Aplicaciones Móviles, Duoc UC. **Integrante: Simon Ojeda**.

La aplicación reúne fichas de museos virtuales, cursos y artículos, con mapa, lectura QR, favoritos, carrito, solicitudes académicas en CLP y avisos. La ficha muestra temperatura y humedad de Open-Meteo mediante Retrofit. El backend expone REST a través de Gateway y Eureka. El catálogo agregado consulta productos con OpenFeign.

## Funciones y perfiles

| Perfil | Cuenta ficticia | Permisos principales |
|---|---|---|
| Cliente | `cliente@demo.cl` | Favoritos, carrito, inscripciones y solicitudes propias. |
| Investigador | `investigador@demo.cl` | Crear, editar y eliminar fichas de museos. |
| Curador | `curador@demo.cl` | Gestionar fichas y publicar avisos. |
| Administrador | `admin@demo.cl` | Gestionar fichas, productos, avisos y estados de solicitudes. |

El registro público asigna Cliente. Los perfiles de ensayo se crean con `MUSEO_DEMO_PASSWORD` en la primera ejecución que tenga esa variable. En el perfil se modifica el nombre y las preferencias. La recuperación de contraseña sigue pendiente.

Las 15 pantallas son bienvenida, inicio de sesión, registro, inicio, mapa, ficha de museo, escáner, resultado QR, catálogo, detalle de producto, favoritos, carrito, solicitudes, avisos y perfil. La cámara usa ZXing y el mapa usa OpenStreetMap y ubicación cuando hay permiso. Room mantiene una caché pública y el historial QR. Las operaciones compartidas persisten en MySQL.

## Ejecutar

1. Instala **JDK 17, MySQL 8.4, Android Studio y SDK 35**. Ejecuta los SQL de `database/` y configura las variables de la [guía de instalación](documentacion-eft/GUIA_INSTALACION.md). Incluye las credenciales únicamente en tu entorno de ejecución.
2. Desde la raíz, ejecuta `./scripts/iniciar-backend.ps1 -Base mysql` y `./scripts/verificar-backend.ps1 -ConSesionDemo`. El script inicia Eureka, usuarios, catálogo, productos y Gateway.
3. Abre la raíz en Android Studio, configura Gradle con JDK 17 y ejecuta `app` en variante `debug`. El emulador conecta con `http://10.0.2.2:8080/`.
4. Ejecuta `./gradlew.bat :app:testDebugUnitTest :app:verificarCoberturaLogica`. Consulta [los resultados comprobados y su alcance](documentacion-eft/INFORME_PRUEBAS_UNITARIAS.md).
5. Cuando termines, ejecuta `./scripts/detener-backend.ps1`.

| Aplicación | Puerto local | Datos |
|---|---:|---|
| Eureka | 8761 | Registro de servicios |
| API Gateway | 8080 | Enrutamiento |
| Usuarios | 8081 | `museo_usuarios` |
| Catálogo | 8082 | `museo_catalogo` |
| Productos | 8083 | `museo_productos` |
| MySQL | 3306 | Tres esquemas |

## Código y evidencia

- `app/` contiene Kotlin, Compose Material 3, ViewModels, repositorios, Retrofit, Room, animaciones y pruebas.
- `backend/` contiene cinco aplicaciones Maven independientes, Spring Boot, Eureka, Gateway, JPA, Flyway y Swagger en los tres servicios de negocio.
- `database/` contiene la preparación de MySQL. `scripts/` contiene arranque, parada y verificaciones.
- [Arquitectura MVVM y diagrama de integración](documentacion-eft/ARQUITECTURA_DEL_SISTEMA.md) · [REST, Swagger y Open-Meteo](documentacion-eft/ENDPOINTS_BACKEND.md) · [Rúbrica](documentacion-eft/MATRIZ_CUMPLIMIENTO_EFT.md).
- [Firma y generación del APK](documentacion-eft/GUIA_GENERACION_APK.md). El APK oficial se adjuntará después de que Simon genere y verifique personalmente la firma académica.
- [Tablero Trello](https://trello.com/b/WLWXs7FH/museoappmovil) · [Historial y colaboración](documentacion-eft/REGISTRO_DE_CAMBIOS.md).

Si el Gateway devuelve 503, comprueba Eureka y los logs de `.backend-run/`. Si el emulador no conecta, abre primero `http://localhost:8080/actuator/health` desde el anfitrión. Si falla MySQL, revisa `MYSQL_PORT`, el host de `museo_app` y los permisos. Si falla Open-Meteo, comprueba Internet en el emulador y usa **Actualizar clima**.
