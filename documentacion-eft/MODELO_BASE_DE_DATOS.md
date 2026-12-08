# Modelo de datos

| Almacenamiento | Tablas y uso |
|---|---|
| MySQL `museo_usuarios` | `usuarios` contiene perfil, BCrypt, preferencias y rol. `avisos` guarda avisos generales. Flyway V2 añade Curador y conserva los perfiles existentes. |
| MySQL `museo_catalogo` | `museos` contiene ficha, enlace, coordenadas y destacado. `favoritos` identifica usuario y museo, con clave foránea al museo dentro del esquema. |
| MySQL `museo_productos` | `productos`, `carritos`, `carrito_lineas`, `solicitudes` y `solicitud_lineas`. Las líneas de solicitud conservan el precio histórico. La baja lógica mantiene referencias. |
| Room `museo_gateway.db` | `museums` y `products` guardan caché pública. `scans` guarda historial QR con unicidad por usuario y código. |

`database/init.sql` crea los tres esquemas. Las migraciones versionadas se encuentran en `backend/ms-*/src/main/resources/db/migration/`. Las referencias a un usuario desde otro servicio usan el identificador de sesión en vez de claves foráneas entre esquemas.
