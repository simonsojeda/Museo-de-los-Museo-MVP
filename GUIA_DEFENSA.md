# Guía de defensa · DSY1105

## Demostración en cinco pasos

1. Inicia MariaDB en XAMPP y ejecuta `.\scripts\iniciar-backend.ps1`. Abre [Eureka](http://localhost:8761/) y muestra los cuatro clientes registrados. Abre Swagger en los puertos [8081](http://localhost:8081/swagger-ui/index.html), [8082](http://localhost:8082/swagger-ui/index.html) y [8083](http://localhost:8083/swagger-ui/index.html).
2. Abre la app **debug**. Entra como Investigador, ve a **Mapa > Agregar ficha**, crea una ficha ficticia y edítala desde el detalle. Ejecuta en phpMyAdmin `SELECT id, name, city FROM museo_catalogo.museos ORDER BY id DESC;`. Muestra cómo el ID de una ficha nueva lo asigna MySQL y cómo desaparece al eliminarla.
3. Entra como Administrador. En **Catálogo > Producto**, crea un libro o curso, edita precio y stock y comprueba el cambio con `SELECT id, title, price, stock, active, deleted FROM museo_productos.productos ORDER BY id DESC;`. Una baja lógica queda con `active=0` y `deleted=1`. Muestra también `GET /api/catalog` desde el Gateway.
4. Entra como Cliente. Guarda un museo favorito, usa el QR manual `MUSEO:1`, agrega un artículo al carrito, cambia la zona y confirma una solicitud ficticia. Prueba también `CURSO:3`. Compara historial y stock en MySQL. Vuelve como Administrador y cambia el estado de la solicitud. Reinicia el backend y abre de nuevo el historial.
5. Ejecuta las pruebas con `.\scripts\ejecutar-pruebas.ps1 -ConDispositivo` si tienes un emulador conectado. Muestra el reporte JUnit, el de instrumentación y los pasos de firma de [INSTALACION.md](INSTALACION.md).

## Qué archivos mostrar

| Tema | Archivo en el proyecto |
|---|---|
| Registro y rutas | [DiscoveryApplication.java](backend/eureka-server/src/main/java/cl/duoc/museo/discovery/DiscoveryApplication.java) y [Gateway application.yml](backend/api-gateway/src/main/resources/application.yml) |
| Comunicación síncrona | [ProductosClient.java](backend/ms-catalogo/src/main/java/cl/duoc/museo/catalogo/configuration/ProductosClient.java) y [CatalogoService.java](backend/ms-catalogo/src/main/java/cl/duoc/museo/catalogo/service/CatalogoService.java) |
| Contraseña y JWT | [UsuarioService.java](backend/ms-usuarios/src/main/java/cl/duoc/museo/usuarios/service/UsuarioService.java) |
| Stock y transacción | [CompraService.java](backend/ms-productos/src/main/java/cl/duoc/museo/productos/service/CompraService.java) |
| MySQL | [init.sql](database/init.sql) y [V1__productos.sql](backend/ms-productos/src/main/resources/db/migration/V1__productos.sql) |
| Retrofit, MVVM y caché | [Api.kt](app/src/main/java/cl/duoc/museodelosmuseos/data/Api.kt), [MuseoViewModel.kt](app/src/main/java/cl/duoc/museodelosmuseos/data/MuseoViewModel.kt) y [MuseoRepository.kt](app/src/main/java/cl/duoc/museodelosmuseos/data/MuseoRepository.kt) |
| Pruebas y firma | [PRUEBAS.md](PRUEBAS.md) y [app/build.gradle.kts](app/build.gradle.kts) |

## Preguntas y respuestas

**¿Qué es un microservicio y por qué hay cinco proyectos?**

Es una aplicación desplegable por sí sola con un contrato HTTP. Tres proyectos tienen responsabilidades de negocio y sus propios datos. Eureka registra servicios y Gateway recibe las solicitudes. Cada proyecto se puede empaquetar con su Maven Wrapper.

**¿Qué hace Eureka?**

Recibe la dirección de cada instancia y mantiene un registro. El Gateway pregunta al registro dónde enrutar las solicitudes de Android. OpenFeign también usa ese registro cuando catálogo consulta a productos.

**¿Qué hace API Gateway?**

Es la dirección única que conoce Retrofit. Tiene reglas como `/api/museums/** → lb://ms-catalogo`. La autorización sigue siendo responsabilidad del microservicio que ejecuta la operación.

**¿Cómo funciona OpenFeign?**

Se escribe una interfaz Java con `@FeignClient(name = "ms-productos")` y un `@GetMapping`. Feign crea la implementación HTTP y LoadBalancer elige una instancia. Es síncrono porque catálogo espera la respuesta para devolver el listado.

**¿Cómo funciona MySQL aquí?**

Un servidor aloja tres esquemas separados. Cada servicio conecta solo a su propio esquema mediante Connector/J y usa un repositorio JPA. Flyway prepara tablas y carga datos de demostración. Un reinicio de Java deja las filas guardadas en MySQL.

**¿Quién valida roles y cómo se guardan las contraseñas?**

Usuarios compara BCrypt y firma el JWT al entrar. Los controladores usan `@PreAuthorize` para permitir operaciones por rol. El UUID de la compra identifica reintentos y los datos del token identifican al dueño del carrito. El registro desde Android se crea como Cliente.

**¿Cómo se conectan Retrofit, MVVM y Spring Boot?**

Compose recoge la acción, el ViewModel actualiza el estado y pide la operación al repositorio. Retrofit convierte la interfaz Kotlin en peticiones HTTP y Gson convierte JSON en objetos. Spring ejecuta el controlador y devuelve datos o un error. El ViewModel traduce esos resultados para la interfaz.

**¿Qué impide que el teléfono altere el precio o compre más de lo disponible?**

La confirmación envía destino, modalidad e identificador. El backend lee precios y stock guardados, calcula el envío y cambia stock, historial y carrito en una transacción. Si una línea falla, revierte el conjunto.

**¿En qué se diferencian las pruebas?**

MockWebServer prueba qué HTTP produce Retrofit y cómo lee JSON y errores. Compose UI Test pulsa controles y revisa lo que ve el usuario. JUnit con corrutinas usa un repositorio falso para comprobar los estados del ViewModel. Las comprobaciones del Gateway y MySQL cubren integración del backend.

**¿Cómo se genera la APK firmada?**

En Android Studio elige **Build > Generate Signed Bundle / APK > APK**, crea o selecciona el keystore, elige **release** y confirma. Guarda la clave fuera del repositorio. Verifica el certificado con `apksigner`. Para una demo firmada con Gateway local en el emulador existe la variante `localDemo`.

**¿Qué mostraría si me piden probar persistencia?**

Crearía una ficha o solicitud y verificaría la fila en Workbench. Luego reiniciaría el proceso y consultaría de nuevo el mismo recurso. En Android, los datos de negocio vienen de MySQL y las lecturas públicas e historial QR local usan Room.

## Guion individual de 15 minutos

| Minutos | Demostración |
|---|---|
| 0–2 | Abre Android Studio y el emulador. Enseña el estado de XAMPP, Eureka y Gateway. Llega con las dependencias descargadas. |
| 2–4 | Sigue un GET en `Api.kt`, repositorio, ViewModel y controlador. Abre Swagger y señala la ruta de Feign hacia productos. |
| 4–7 | Entra como Investigador y ejecuta alta, edición y baja de una ficha temporal. Enseña el GET posterior y la fila en phpMyAdmin. Muestra Open-Meteo en la misma ficha. |
| 7–9 | Abre el reporte JaCoCo, el informe de JUnit y la evidencia de firma. Identifica las contribuciones propias y las tareas reales de Trello con sus enlaces si los tienes. |
| 9–14 | Ejecuta una modificación funcional en vivo. Empieza con una versión que compile y muestra qué falla o cambia antes y después. |
| 14–15 | Resume qué cambió, qué prueba lo demuestra y qué datos se guardan en cada base. |

La ponderación del 40% de IE 3.1.3 fue indicada en el encargo del estudiante. Conserva los ejercicios en tu copia de preparación y práctica con anticipación.

## Tres ejercicios de modificación en vivo

### 1. Interfaz Compose

- Archivo `app/src/main/java/cl/duoc/museodelosmuseos/ui/MuseoApp.kt`, función `MuseumWeather`.
- Cambia la etiqueta **Actualizar clima** por **Consultar clima nuevamente**. Además, cambia el texto de carga a **Consultando clima del museo…**.
- Actualiza el selector de texto en `MuseoScreensTest.kt`. Compila con `.\gradlew.bat :app:assembleDebug`, abre la ficha y pulsa el botón. En el emulador ejecuta `.\gradlew.bat :app:connectedDebugAndroidTest`.
- Explica cómo el ViewModel mantiene el estado y cómo Compose vuelve a dibujar la interfaz con la respuesta.

### 2. Regla de negocio del envío

- Archivos `app/src/main/java/cl/duoc/museodelosmuseos/domain/Rules.kt` y `backend/ms-productos/src/main/java/cl/duoc/museo/productos/service/CompraService.java`.
- Cambia el multiplicador exprés de `1.6` a `1.5` en ambos lugares. Ajusta la etiqueta del interruptor a **+50%** en `MuseoApp.kt`.
- Actualiza el valor esperado de la prueba exprés en `RulesTest.kt`. Ejecuta `.\gradlew.bat :app:testDebugUnitTest`, recompila el backend con `.\scripts\iniciar-backend.ps1` después de detenerlo y registra una compra de ensayo.
- Explica que Android muestra una estimación y que el backend vuelve a calcular el total con los datos persistidos.

### 3. Validación del endpoint de museos

- Archivos `backend/ms-catalogo/src/main/java/cl/duoc/museo/catalogo/dto/CatalogoDto.java` y `backend/ms-catalogo/src/main/java/cl/duoc/museo/catalogo/service/CatalogoService.java`.
- Aumenta de 3 a 4 el mínimo del nombre en la anotación `@Size` y en la comprobación posterior al recorte. Alinea el formulario `MuseumEditDialog` y su prueba Compose con el mismo mínimo.
- Detén el backend y vuelve a iniciarlo sin `-SinCompilar`. Con un token de Investigador, intenta un POST desde Swagger con nombre de tres letras y confirma HTTP 400. Repite con un nombre válido, comprueba HTTP 201 y elimina el registro temporal.
- Explica la diferencia entre validar un DTO recibido y aplicar una regla después de normalizar sus espacios.

## Repaso temático para el cuestionario

El cuestionario oficial de 100 preguntas no estaba adjunto. Estas son ideas para explicar con tu código.

| Tema | Qué practicar |
|---|---|
| Kotlin | Nulabilidad, `data class`, valores inmutables, `when`, lambdas y funciones `suspend`. Ejemplo en `OpenMeteo.kt`. |
| Compose | Recomposición, estado elevado, `rememberSaveable`, `LaunchedEffect`, navegación y semántica de pruebas. |
| MVVM | La pantalla observa `StateFlow`, el ViewModel coordina operaciones y el repositorio abstrae las fuentes. |
| Retrofit | URL base, anotaciones de rutas y consultas, DTO/Gson, manejo de HTTP y de desconexión. Compara Gateway y Open-Meteo. |
| Corrutinas | `viewModelScope`, cancelación y reemplazo de una petición obsoleta. |
| Spring Boot | Beans, inyección, controlador, servicio, DTO y diferencias entre 400, 401, 403, 404 y 503. |
| JPA y SQL | Entidad, repositorio, clave primaria, transacción de checkout, Flyway y esquema por microservicio. |
| Eureka y Gateway | Registro, descubrimiento, rutas `lb://` y cómo Feign resuelve `ms-productos`. |
| CRUD | POST 201, GET 200, PUT 200, DELETE 204 y GET posterior 404. Permisos por rol e ID de operación idempotente en compra. |
| Pruebas | Repositorio falso, MockWebServer, Compose, Room instrumentado y diferencia entre éxito y cobertura. |
| Publicación | APK debug, build release, JKS, alias, huella de firma, clave de actualización y configuración local/HTTPS. |
