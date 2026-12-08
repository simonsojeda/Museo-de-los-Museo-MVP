# Usuarios

Puerto local `8081`. Esquema `museo_usuarios`. Registro, login con JWT, perfil, preferencias y avisos. Curador y Administrador pueden publicar avisos. La recuperación de contraseña sigue pendiente. Swagger en `/swagger-ui/index.html`.

Con JDK 17, ejecuta `.\mvnw.cmd -B package` desde este módulo para verificar y empaquetar. Arranca en el orden y con las variables de la [guía backend](../README.md). Las rutas se consultan en el [contrato HTTP](../../documentacion-eft/ENDPOINTS_BACKEND.md).
