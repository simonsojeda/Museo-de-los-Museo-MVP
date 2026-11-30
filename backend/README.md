# Backend de Museo de los Museos

Cada carpeta es un proyecto Spring Boot independiente con Maven Wrapper y JDK 17.

| Carpeta | Puerto | Función | Base |
|---|---:|---|---|
| `eureka-server/` | 8761 | Registro y descubrimiento | — |
| `api-gateway/` | 8080 | Entrada de Android y enrutamiento | — |
| `ms-usuarios/` | 8081 | Cuentas, perfiles y avisos | `museo_usuarios` |
| `ms-catalogo/` | 8082 | Museos y favoritos. Consulta productos por OpenFeign. | `museo_catalogo` |
| `ms-productos/` | 8083 | Productos, stock, compras y solicitudes | `museo_productos` |

Desde la raíz del repositorio, sigue [la instalación de XAMPP](../INSTALACION.md), importa [el SQL](../database/init.sql) y configura las variables de entorno en PowerShell. Inicia los servicios y comprueba el catálogo y el CRUD.

```powershell
.\scripts\iniciar-backend.ps1 -Base mariadb
.\scripts\verificar-backend.ps1 -ConSesionDemo
.\scripts\probar-crud-museo.ps1
```

El panel de Eureka está en [localhost:8761](http://localhost:8761) y el Gateway en [localhost:8080](http://localhost:8080/actuator/health). Para MySQL Server usa `-Base mysql` y los permisos de [permisos.sql](../database/permisos.sql). La aplicación Android se conecta al Gateway en `http://10.0.2.2:8080/` desde el emulador.

Para ejecutar una segunda instancia de pruebas cuando los puertos están ocupados, define `$env:MUSEO_PORT_OFFSET = '10000'` en la misma terminal antes de iniciar. Los scripts de verificación y CRUD usan ese desplazamiento. Para conectar el emulador con la configuración Android incluida, usa los puertos estándar.

## Verificación de la reorganización

Los cinco proyectos se empaquetaron con JDK 17. En Linux, con MariaDB 10.11.18 y puertos desplazados para el entorno de pruebas, se comprobó el registro de los cuatro clientes en Eureka, Swagger, las sesiones de los tres perfiles y la consulta de catálogo mediante Feign. La prueba CRUD devolvió POST 201, GET 200, PUT 200, GET 200, DELETE 204 y GET 404. La consulta SQL confirmó que se retiró la ficha temporal.
