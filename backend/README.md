# Backend · Museo de los Museos

Cinco aplicaciones Spring Boot independientes con Java 17, Maven Wrapper y persistencia en MySQL 8.4. Los servicios usan Flyway y JPA. Gateway enruta mediante Eureka y Catálogo consulta Productos con OpenFeign.

| Módulo | Puerto | Función |
|---|---:|---|
| [Eureka](eureka-server/README.md) | 8761 | Registro de instancias |
| [Gateway](api-gateway/README.md) | 8080 | Entrada HTTP de Android |
| [Usuarios](ms-usuarios/README.md) | 8081 | Autenticación, perfiles y avisos |
| [Catálogo](ms-catalogo/README.md) | 8082 | Museos, favoritos y catálogo agregado |
| [Productos](ms-productos/README.md) | 8083 | Productos, cursos, carrito y solicitudes |

Aplica `../database/init.sql` y `../database/permisos.sql` siguiendo la [instalación](../documentacion-eft/GUIA_INSTALACION.md). En la raíz ejecuta `./scripts/iniciar-backend.ps1 -Base mysql`, `./scripts/verificar-backend.ps1 -ConSesionDemo` y `./scripts/probar-crud-museo.ps1`. Para empaquetar y ejecutar las pruebas de un módulo desde su carpeta usa `./mvnw.cmd -B package`.

[Puertos, endpoints y Swagger](../documentacion-eft/ENDPOINTS_BACKEND.md) · [Modelo de datos](../documentacion-eft/MODELO_BASE_DE_DATOS.md) · [Verificación](../documentacion-eft/INFORME_PRUEBAS_UNITARIAS.md).
