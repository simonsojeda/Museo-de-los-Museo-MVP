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
