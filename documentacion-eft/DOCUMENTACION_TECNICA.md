# Documentación técnica

**Android** usa Kotlin, Compose Material 3, un ViewModel de aplicación y uno de clima, flujos de estado, Retrofit, Room y Android Keystore. El repositorio de datos combina endpoints del Gateway con la caché local. La UI muestra estados de carga y error y ejecuta validaciones de negocio de `domain/Rules.kt`. Los requests de creación llevan un UUID en checkout e inscripción.

**Backend** usa Java 17, Spring Boot y Maven. Eureka registra las aplicaciones. API Gateway enruta a servicios por identificador. Catálogo usa Feign para consultar productos. Los controladores convierten HTTP a DTO, los servicios aplican reglas y los repositorios JPA operan sobre esquemas MySQL separados. Flyway versiona el DDL.

**Sesión y autorización.** Usuarios autentica con BCrypt y genera JWT HS256. El registro crea el rol Cliente y los servicios comprueban roles en las rutas. Curador puede editar fichas y crear avisos. Investigador puede editar fichas. Administrador puede además gestionar productos y solicitudes. El cierre de sesión del cliente borra la sesión local. La recuperación de contraseña aún no tiene implementación.

**Recursos y servicios externos.** ZXing captura códigos QR y el mapa consulta ubicación del dispositivo con permiso. Las notificaciones disparadas desde Android son locales. El clima se obtiene con Retrofit HTTPS a Open-Meteo por coordenadas, con cliente separado del Gateway.

[Arquitectura](ARQUITECTURA_DEL_SISTEMA.md) · [Rutas](ENDPOINTS_BACKEND.md) · [Modelo de datos](MODELO_BASE_DE_DATOS.md) · [Código](MAPA_CODIGO_EFT.md).
