# Pruebas verificadas en la consolidación EFT

Base funcional probada: `7aa64c7`. Los commits posteriores documentan la ejecución.

| Prueba | Casos | Fallos | Errores | Omitidos |
|---|---:|---:|---:|---:|
| Android JUnit, MockK, MockWebServer y dobles de prueba | 39 | 0 | 0 | 0 |
| Spring JUnit 5 y Mockito, Usuarios | 1 | 0 | 0 | 0 |
| Spring JUnit 5 y Mockito, Catálogo | 1 | 0 | 0 | 0 |
| Spring JUnit 5 y Mockito, Productos | 1 | 0 | 0 | 0 |

Gradle 8.7 con JDK 17 y SDK 35 ejecutó `:app:testDebugUnitTest` y `:app:verificarCoberturaLogica`. Maven empaquetó con JDK 17 Eureka, Gateway y los tres servicios de negocio. Eureka y Gateway carecen de casos unitarios propios en esta revisión. Los XML de [evidencia](evidencias/) omiten propiedades de la JVM y salidas auxiliares.

## JaCoCo Android

| Métrica | Cubiertas / totales | Resultado |
|---|---:|---:|
| Líneas | 485 / 502 | **96,61%** |
| Ramas | 195 / 255 | 76,47% |
| Métodos | 291 / 363 | 80,17% |

La barrera del **80% de líneas de lógica** pasó. El alcance configurado es `data` y `domain`, incluidas conversiones DTO, repositorios, ViewModels y cifrado de sesión. Se excluyen Compose, `MainActivity`, Room y adaptadores `RoomCatalogStore` y `SessionStore` dependientes de Android. El [HTML](evidencias/jacoco-html/index.html) y el [XML](evidencias/reporteCoberturaLogica.xml) detallan el denominador. El porcentaje no representa cobertura de toda la UI ni del backend.

## Verificación fuera de JVM

La API pública Open-Meteo respondió HTTP 200 y el cliente Retrofit de producción deserializó una medición real en JVM. Queda por verificar la pantalla de clima y el flujo Android/Gateway en un dispositivo, junto con cámara, GPS, animaciones, navegación y Room. La prueba de integración HTTP/SQL con MySQL está en la evidencia de esta entrega.

## APK y compilación

Las tareas `:app:assembleDebug`, `:app:assembleRelease`, `:app:assembleLocalDemo` y `:app:assembleDebugAndroidTest` terminaron correctamente. `apksigner` aceptó la firma v2 de desarrollo de debug. Release y localDemo se ensamblaron sin la llave académica y quedaron sin firma. No se ejecutó la instrumentación en un dispositivo. Los avisos de deprecación de iconos Compose se registraron durante la compilación.

## Resultado de integración MySQL

MySQL Community Server 8.4.7 ejecutó las migraciones de los tres servicios. Los cinco procesos alcanzaron `UP`; Eureka mostró los cuatro clientes, Gateway enrutó y Feign devolvió artículos. El Retrofit compilado de producción leyó museos y catálogo desde JVM contra ese Gateway. La prueba HTTP obtuvo cuatro sesiones, registró un Cliente y verificó su cambio de perfil. Curador publicó un aviso, mientras Investigador recibió 403 para esa operación y Curador recibió 403 en gestión de productos.

El CRUD de museo devolvió POST 201, GET 200 y PUT 200. SQL y GET confirmaron el cambio tras reiniciar Catálogo. Después, DELETE devolvió 204, GET devolvió 404 y SELECT confirmó la ausencia. Durante el reinicio inicial el Gateway devolvió temporalmente 500 y 503. Al repetir se esperó la recuperación de la ruta y se obtuvo el resultado final. Swagger respondió en los tres servicios de negocio. Los puertos desplazados del ensayo evitaron usar puertos compartidos del entorno. Los puertos normales constan en el README.

[Salida de verificación MySQL y Gateway](evidencias/integracion-mysql.txt).
