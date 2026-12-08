# Arquitectura

```mermaid
flowchart LR
  A[Android Compose MVVM] -->|Retrofit HTTP en desarrollo| G[API Gateway 8080]
  G -->|lb usuarios| U[ms-usuarios 8081]
  G -->|lb catalogo| C[ms-catalogo 8082]
  G -->|lb productos| P[ms-productos 8083]
  C -->|OpenFeign por nombre| P
  E[Eureka 8761] --- G
  E --- U
  E --- C
  E --- P
  U --> DU[(museo_usuarios)]
  C --> DC[(museo_catalogo)]
  P --> DP[(museo_productos)]
  A --- R[(Room local)]
```

La configuración local usa MariaDB JDBC mediante el perfil `mariadb`. El perfil predeterminado de cada JAR sigue ofreciendo MySQL Connector/J y `jdbc:mysql:`. Las migraciones compartidas se ejecutan por esquema. Cada aplicación Java es un proceso con `pom.xml`, configuración y clase principal propios. **JDK 17**, **Spring Boot 3.5.16**, **Spring Cloud 2025.0.3** y **springdoc-openapi 2.8.17** y **Flyway 11.20.3** son las versiones fijadas. Android arranca con Gradle 8.7, AGP 8.6.1, Kotlin 1.9.24 y SDK 35.

## Flujo de una consulta

1. `MuseoApi.catalog()` solicita `GET /api/catalog` al Gateway.
2. La ruta del Gateway resuelve `lb://ms-catalogo` con Eureka.
3. `CatalogoController` entrega el trabajo a `CatalogoService`, que llama a `ProductosClient`.
4. OpenFeign convierte la llamada a `GET /api/products`. Spring Cloud LoadBalancer elige una instancia registrada con nombre `ms-productos`.
5. `ms-productos` lee su base, devuelve sus artículos publicados y el Gateway reenvía la respuesta. Si productos está caído, catálogo devuelve HTTP 503.

Eureka registra direcciones y el estado observado de los procesos. Gateway y Feign consultan ese registro. Las migraciones de cada servicio se encuentran en `src/main/resources/db/migration` y Flyway anota cuáles aplicó en su esquema.

## Datos y permisos

- **Usuarios** verifica contraseñas con BCrypt y emite JWT HS256 de 8 horas. El servidor asigna Cliente al registro. Cada API de negocio valida firma, emisor, vencimiento y rol. Android conserva el token cifrado con una clave de Android Keystore. El cierre de sesión local lo borra del dispositivo.
- **Catálogo** guarda museos y favoritos. Las bajas de museos eliminan sus favoritos asociados mediante una clave foránea del mismo esquema. Cliente solo ve sus propios favoritos. Administrador e Investigador crean, editan y eliminan fichas.
- **Productos** guarda artículos y cursos, carritos por cliente, solicitudes e ítems con precio al momento de comprar. Administrador puede publicar, desactivar o eliminar. La eliminación es lógica en MySQL para preservar referencias históricas. La cantidad cero quita una línea del carrito.
- **Compra e inscripción** reservan cupos o descuentan stock, validan precios y cantidades y guardan la solicitud en una transacción. La compra vacía el carrito dentro de esa transacción. Se bloquean filas de productos por ID ascendente para reducir conflictos concurrentes. Repetir el mismo UUID de una operación confirmada para el mismo usuario devuelve la solicitud existente.
- **Avisos** generales se publican en usuarios. Android muestra también la actividad del historial y conserva el botón de notificación local. El mapa sigue consultando los mosaicos de OpenStreetMap y usa ubicación del dispositivo cuando hay permiso.

## Android y datos del MVP

`MuseoApp.kt` renderiza Compose y envía acciones. `MuseoViewModel.kt` prepara estado y coordina operaciones. `MuseoRepository.kt` define el contrato que puede implementarse con un repositorio falso para los tests. `GatewayMuseoRepository` llama a Retrofit y actualiza la caché pública de Room con una transacción.

La base anterior, `museo_demo.db`, queda intacta en una instalación actualizada. La app usa `museo_gateway.db` para una caché de lecturas públicas y para el historial QR local de la sesión nueva. Requiere iniciar sesión con una cuenta del backend. Evita desinstalar la app o borrar sus datos si necesitas conservar el archivo anterior. Para instalar encima de una instalación previa se requiere una APK firmada con la misma clave y el mismo identificador de aplicación.

El backend inicial conserva los IDs de museo y producto del 1 al 6. Las filas creadas localmente en el MVP no se importan automáticamente, porque sus IDs pueden corresponder a otro usuario o recurso en el servidor. Si necesitas transferirlas, exporta las tablas con **App Inspection > Database Inspector** mientras la versión anterior depurable tiene la base abierta. Desde la versión nueva depurable también puedes detener la app y guardar una copia de los archivos `museo_demo.db`, `museo_demo.db-wal` y `museo_demo.db-shm`, si existen, mediante **Device Explorer**. Vuelve a registrar las cuentas ficticias en el backend y revisa las referencias por correo, nombre y tipo antes de recrear fichas, artículos o favoritos. Conserva las solicitudes y lecturas QR históricas en la exportación. Los hashes del MVP quedan en la base antigua.

Por defecto los cinco procesos escuchan en el bucle local del equipo. Para una instalación distribuida, cada instancia debe publicar una IP alcanzable con `MUSEO_INSTANCE_IP`, escuchar en la interfaz apropiada con `MUSEO_BIND_ADDRESS` y apuntar a un Eureka alcanzable con `EUREKA_URL`. La configuración de Windows usa los valores locales.

## Open-Meteo

`OpenMeteo.kt` crea un cliente Retrofit HTTPS separado, sin credenciales del Gateway. El endpoint `GET /v1/forecast` recibe latitud y longitud de la ficha, `current=temperature_2m,relative_humidity_2m` y `timezone=auto`. El repositorio valida coordenadas y los campos devueltos. `WeatherViewModel.kt` cancela consultas obsoletas, distingue red, HTTP y datos incompletos y publica estados de carga, respuesta o error. El bloque dentro de la ficha muestra valores y unidades de Open-Meteo. **Actualizar clima** vuelve a consultar. Los museos se administran en MariaDB/MySQL. El clima se consulta bajo demanda y no se guarda en el catálogo.
