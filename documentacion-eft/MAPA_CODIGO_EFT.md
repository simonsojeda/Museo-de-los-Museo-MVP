# Mapa del código

| Área | Punto de entrada |
|---|---|
| Android UI | `app/src/main/java/cl/duoc/museodelosmuseos/ui/MuseoApp.kt`. Rutas, formularios, avisos, mapa y escáner. |
| Permisos | `MainActivity.kt`, `MuseoApp.kt` y manifiesto Android. |
| Datos Android | `data/MuseoViewModel.kt`, `MuseoRepository.kt`, `Api.kt`, `Models.kt`, `CatalogStore.kt`, `SessionStore.kt`. |
| Clima | `data/OpenMeteo.kt` y `WeatherViewModel.kt`. |
| Reglas | `domain/Rules.kt` y tests en `app/src/test`. |
| Enrutamiento | `backend/api-gateway/src/main/resources/application.yml` y Eureka. |
| Operaciones Java | `backend/ms-*/src/main/java`. Revisar `controller`, `service`, `repository`, `dto` y `entity`. |
| MySQL | `database/` y migraciones Flyway por servicio. |
| Pruebas en dispositivo | `app/src/androidTest`. Compose, Room y Retrofit. |

Para demostrar polimorfismo, compara el contrato `MuseoRepository`, la implementación del Gateway y el repositorio falso del test de ViewModel. Para explicar una regla de negocio, sigue el checkout desde Compose hasta la transacción Java.
