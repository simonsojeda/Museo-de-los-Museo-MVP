# Pruebas y evidencia · 29 de noviembre de 2026

## Repetir en Windows

Ejecuta desde la raíz con JDK 17 y SDK 35.

```powershell
.\scripts\ejecutar-pruebas.ps1
.\gradlew.bat :app:verificarCoberturaLogica
adb devices -l
.\scripts\ejecutar-pruebas.ps1 -ConDispositivo
```

Con el emulador y el backend de ensayo activos, ejecuta también `.\scripts\ejecutar-pruebas.ps1 -ConDispositivo -ConCrudReal`. Usa una contraseña exclusiva de demostración en `MUSEO_DEMO_PASSWORD` porque Gradle la pasa a la instrumentación. El test abre la app de prueba en Android, usa la configuración Retrofit y autentica al Investigador. Crea una ficha temporal, lee, edita, vuelve a leer, elimina y espera un GET 404. Otro test abre y reabre una base de ensayo para comprobar catálogo e historial QR en Room. El recorrido visual completo está en [la validación por pantalla](docs/VALIDACION_PANTALLAS.md).

## Resultado JVM

| Suite | Ejecutadas | Fallos | Qué prueba |
|---|---:|---:|---|
| `MuseoApiTest` | 6 | 0 | Contrato HTTP, CRUD Retrofit, errores y serialización |
| `GatewayRepositoryTest` | 5 | 0 | Cache sin reemplazos parciales, token, rutas según ID, compras e historial |
| `MuseoViewModelTest` | 16 | 0 | Carga, errores, GET posterior, CRUD, perfiles, QR, carrito e idempotencia |
| `WeatherRepositoryTest` | 2 | 0 | HTTP, campos y coordenadas, desconexión y datos incompletos |
| `WeatherViewModelTest` | 2 | 0 | Carga, éxito, error, cancelación y reintento |
| `RulesTest` | 6 | 0 | Formulario, coordenadas, cantidad, cotizador y totales |
| `SessionCipherTest` | 1 | 0 | Cifrado y descifrado de sesión, nonce y clave incorrecta |
| **Total** | **38** | **0** | **0 errores, 0 omitidas** |

## JaCoCo

`verificarCoberturaLogica` aplica el mínimo de **80% de líneas**. El control pasó. Las métricas corresponden a los contadores originales del XML y el HTML de JaCoCo 0.8.13.

| Métrica | Cubiertas / total | Cobertura |
|---|---:|---:|
| Líneas | 485 / 502 | **96,61%** |
| Métodos | 291 / 363 | 80,17% |
| Clases | 110 / 112 | 98,21% |
| Ramas | 195 / 255 | 76,47% |

El alcance incluye las clases compiladas de `data` y `domain`: ViewModels, repositorios Gateway y clima, DTO y conversiones, validadores, carrito, cotizador y AES/GCM. Quedan fuera de la métrica JVM la interfaz Compose y `MainActivity`, las clases de Room y su adaptador `RoomCatalogStore`, y el adaptador de Android Keystore `SessionStore`. Los adaptadores dependen de Android. La lógica de sesión y el algoritmo de cifrado sí entran en la métrica. Las clases Java de los microservicios se verificaron por HTTP y SQL y tienen un alcance separado.

- **JaCoCo HTML** `app/build/reports/jacoco/reporteCoberturaLogica/html/index.html`
- **JaCoCo XML** `app/build/reports/jacoco/reporteCoberturaLogica/reporteCoberturaLogica.xml`
- **JUnit HTML** `app/build/reports/tests/testDebugUnitTest/index.html`
- **JUnit XML** `app/build/test-results/testDebugUnitTest/`
- **Instrumentación HTML al ejecutar en dispositivo** `app/build/reports/androidTests/connected/debug/index.html`

## Integración comprobada

- Los cinco JAR se empaquetaron con JDK 17. PowerShell inició, verificó y detuvo los servicios en Linux con MariaDB 10.4.32. Eureka mostró cuatro clientes `UP`. Swagger respondió en los tres servicios de negocio y las tres sesiones funcionaron.
- HTTP y SQL verificaron CRUD de museo, permisos, favoritos, artículos, stock, compras, cupos e historial. Cambiar un artículo en productos se reflejó en el catálogo obtenido por Feign.
- Se creó y editó una ficha de ensayo, se reiniciaron MariaDB y los servicios Spring y se comprobó el mismo resultado con GET 200 y SELECT. Luego DELETE devolvió 204, el GET devolvió 404 y SELECT confirmó cero filas para ese ID.
- El perfil alternativo también arrancó los cinco procesos con MySQL 8.4.7. El cliente Retrofit de Android, ejecutado en JVM, comprobó POST, GET, PUT, GET, DELETE y GET 404 contra ese Gateway.
- La solicitud HTTPS a Open-Meteo en las coordenadas `-33.4489, -70.6693` devolvió `current`, `current_units` y zona `America/Santiago`. Una ejecución JVM del cliente Retrofit compilado del proyecto también obtuvo y deserializó una lectura real. MockWebServer comprobó latitud, longitud, parámetros y desconexión.

## Android instalado y firma

Se compilaron los APK de instrumentación, debug, release sin firma y localDemo sin firma. Los **7 casos Compose y 2 casos Android/Room o Retrofit** quedaron pendientes de ejecución. El entorno carece de `/dev/kvm` y `adb devices -l` falló al inicializar el daemon porque el directorio de usuario del entorno es de solo lectura. El intento `:app:connectedDebugAndroidTest` se detuvo con `Could not create ADB Bridge` antes de ejecutar casos. La suite instrumentada y las verificaciones visuales, cámara, mapas y rotación deben ejecutarse en Windows. La firma release requiere una clave autorizada y la URL HTTPS del Gateway o la variante local documentada.
