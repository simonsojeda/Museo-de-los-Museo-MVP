# Endpoints

La base de Android es el **Gateway**. Para PowerShell local usa `http://127.0.0.1:8080`. Las rutas autenticadas reciben `Authorization: Bearer <token>`. El token se obtiene con registro o login. `ADMIN` es el código del rol Administrador.

| Método y ruta | Acceso | Entrada o resultado |
|---|---|---|
| `POST /api/auth/register` | Público | `displayName,email,password,avatar` → sesión Cliente, 201 |
| `POST /api/auth/login` | Público | `email,password,role` → sesión, 200 |
| `GET /api/profile` | Autenticado | Perfil sin contraseña |
| `PUT /api/profile` | Autenticado | `displayName` |
| `GET, PUT /api/profile/preferences` | Autenticado | `notifications,reduceMotion,language` |
| `GET /api/notices` | Autenticado | Avisos generales |
| `POST /api/notices` | Administrador, Curador | `title,message` → aviso, 201 |
| `GET /api/museums`, `GET /api/museums/{id}` | Público | Listado y detalle de fichas |
| `POST /api/museums`, `PUT /api/museums/{id}` | Administrador, Investigador, Curador | Ficha → 201 o 200 |
| `DELETE /api/museums/{id}` | Administrador, Investigador, Curador | Baja y eliminación de favoritos de la ficha, 204 |
| `GET /api/favorites` | Cliente | Favoritos de la cuenta |
| `PUT, DELETE /api/favorites/{id}` | Cliente | Guardar o quitar el museo, 204 |
| `GET /api/catalog` | Público | Artículos publicados, leídos con Feign |
| `GET /api/products`, `GET /api/products/{id}` | Público | Artículos y cursos publicados |
| `GET /api/products/manage` | Administrador | Publicados y desactivados |
| `POST /api/products`, `PUT /api/products/{id}` | Administrador | Artículo o curso → 201 o 200 |
| `DELETE /api/products/{id}` | Administrador | Baja lógica, 204 |
| `GET /api/cart` | Cliente | Líneas de la cuenta |
| `PUT /api/cart/{productId}` | Cliente | `quantity` entre 0 y 50, 204 |
| `POST /api/requests/checkout` | Cliente | `zone,express,operationId` → solicitud, 201 |
| `POST /api/requests/enrollments` | Cliente | `productId,operationId` → inscripción, 201 |
| `GET /api/requests` | Autenticado | Historial propio. Administrador consulta todos. |
| `PATCH /api/requests/{id}/status` | Administrador | `status` → solicitud actualizada |

Una ficha envía `name,country,city,description,project,lat,lon,virtualUrl,featured`. Un artículo envía `title,category,description,price,stock,weightKg,imageKind,active`. Usa la categoría `Cursos` para inscripciones. Los cuerpos de alta omiten ID. En checkout, `zone` acepta `METROPOLITANA`, `REGIONES`, `AMERICA` y `EUROPA`. El servidor calcula el total. `operationId` es un UUID generado al intentar registrar la operación.

Estados típicos de error incluyen 400 para datos inválidos, 401 para sesión o credenciales inválidas, 403 para permisos insuficientes, 404 para recursos ausentes, 409 para conflictos de correo, stock o carrito, y 503 para servicios temporalmente indisponibles.

## Swagger UI local

- Usuarios, [localhost:8081/swagger-ui/index.html](http://localhost:8081/swagger-ui/index.html)
- Catálogo, [localhost:8082/swagger-ui/index.html](http://localhost:8082/swagger-ui/index.html)
- Productos, [localhost:8083/swagger-ui/index.html](http://localhost:8083/swagger-ui/index.html)

Usa **Authorize** para cargar el JWT. El documento JSON de cada servicio está en `/v3/api-docs`. En la app Android las operaciones se realizan a través del puerto 8080.

## API externa

Android consulta directamente `https://api.open-meteo.com/v1/forecast` mediante un segundo Retrofit. Se envían `latitude`, `longitude`, `current=temperature_2m,relative_humidity_2m` y `timezone=auto`. Los objetos `current` y `current_units` proveen hora, temperatura, humedad y unidades. Esta ruta externa no pertenece al Gateway.

La recuperación de contraseña todavía carece de endpoint y pantalla.
