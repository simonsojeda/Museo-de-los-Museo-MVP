# Museo de los Museos

Proyecto académico de Duoc UC para **DSY1105 · Evaluación 3 / Parcial 4**. Android combina museos virtuales, cursos y artículos, con solicitudes y envíos simulados en CLP. El proyecto incluye las 15 pantallas del MVP, tres perfiles y cinco aplicaciones Spring Boot ejecutables.

## Inicio en Windows

1. Instala JDK 17, XAMPP con MariaDB y phpMyAdmin, Android Studio y Android SDK 35. Configura las bases y variables como indica [INSTALACION.md](INSTALACION.md).
2. Desde la raíz, ejecuta en PowerShell.

   ```powershell
   .\scripts\iniciar-backend.ps1
   .\scripts\verificar-backend.ps1 -ConSesionDemo
   ```
3. Abre esta carpeta en Android Studio, sincroniza Gradle, inicia un emulador y ejecuta la variante **debug** de `app`.
4. Al terminar, ejecuta `.\scripts\detener-backend.ps1`. MariaDB conserva los datos.

## Proyectos

Los cinco proyectos Maven se encuentran en [backend](backend/README.md). Android Studio abre el proyecto desde la raíz.

| Proyecto | Puerto | Responsabilidad | Base |
|---|---:|---|---|
| `eureka-server` | 8761 | Registro y descubrimiento | — |
| `api-gateway` | 8080 | Entrada de la aplicación Android | — |
| `ms-usuarios` | 8081 | Sesión, roles, perfil, preferencias y avisos | `museo_usuarios` |
| `ms-catalogo` | 8082 | Museos, favoritos y catálogo público agregado | `museo_catalogo` |
| `ms-productos` | 8083 | Artículos, cursos, carrito, stock y solicitudes | `museo_productos` |

Android usa Kotlin, Compose, MVVM, Retrofit y Room. Retrofit envía solicitudes al Gateway. El Gateway resuelve los servicios con Eureka y Spring Cloud LoadBalancer. Cuando recibe `GET /api/catalog`, `ms-catalogo` llama a `ms-productos` con OpenFeign por nombre de servicio.

### Cuentas de demostración

| Perfil | Correo |
|---|---|
| Cliente | `cliente@demo.cl` |
| Administrador | `admin@demo.cl` |
| Investigador | `investigador@demo.cl` |

La clave de cada cuenta se toma de `MUSEO_DEMO_PASSWORD` al crearla por primera vez. El registro desde Android crea cuentas Cliente. Usa datos personales ficticios. Las solicitudes, precios y cotizaciones son académicos. Se incluye OpenStreetMap para el mapa y ZXing para cámara y QR manual. La ficha consulta temperatura y humedad reales a Open-Meteo mediante un cliente Retrofit HTTPS independiente. Los QR de demostración están en [docs/qr_pruebas](docs/qr_pruebas).

## Lectura y defensa

- [Instalación en Windows, configuración de red y firma](INSTALACION.md)
- [Arquitectura y transición desde Room](ARQUITECTURA.md)
- [Rutas HTTP, roles y Swagger](ENDPOINTS.md)
- [Ejecución de pruebas y resultados](PRUEBAS.md)
- [Guía de defensa](GUIA_DEFENSA.md)
- [Informe de modificaciones](INFORME_CAMBIOS.md)
- [Matriz de auditoría y cumplimiento provisional](MATRIZ_AUDITORIA.md)
- [Validación por pantalla](docs/VALIDACION_PANTALLAS.md)

`mock_api/`, el material de planificación y la trazabilidad original quedan como referencia histórica del MVP. El arranque actual usa Spring Boot con MariaDB por defecto y admite MySQL como alternativa.

## Solución de problemas frecuentes

- **SQL no responde.** Confirma la versión y puerto en phpMyAdmin. Si hay dos servidores SQL en el mismo equipo, selecciona el puerto real con `MYSQL_PORT` y el modo correcto con `-Base`.
- **Gateway devuelve 503.** Ejecuta `.\scripts\verificar-backend.ps1` y comprueba Eureka y `.backend-run/`.
- **Android no encuentra el Gateway.** Usa un emulador y la variante `debug` para `10.0.2.2:8080`. El anfitrión debe poder abrir `http://localhost:8080/actuator/health`.
- **Clima sin conexión.** El bloque Open-Meteo necesita Internet desde Android. Pulsa **Actualizar clima** cuando se recupere el acceso. Los datos de la ficha vienen del Gateway.
- **APK de versión distinta.** Android exige la misma clave para actualizar una instalación. Exporta la base anterior antes de desinstalar si necesitas sus datos.
