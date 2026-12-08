# Entrega Final Transversal DSY1105 — Museo de los Museos

## Resumen

Consolida la aplicación Android Kotlin y los cinco proyectos Spring Boot a partir del último historial disponible. Incorpora MySQL como único motor del backend y añade el rol Curador, que puede editar fichas y publicar avisos.

## Arquitectura

Compose y MVVM usan Retrofit a través del Gateway, Eureka y tres servicios de negocio. Room guarda caché e historial QR. MySQL conserva datos compartidos. La consulta de Open-Meteo usa un cliente Retrofit propio.

## Verificación

- 39 pruebas JVM de Android y 3 pruebas Java aprobadas.
- JaCoCo cubre 485 de 502 líneas de lógica Android (96,61%). Ramas 195 de 255 (76,47%).
- Android ensambla en las variantes debug, release y localDemo. Los cinco Maven empaquetan con JDK 17.
- MySQL 8.4.7, Eureka, Gateway, Feign, cuatro roles, registro, perfil, CRUD con reinicio de Catálogo, Retrofit JVM y Swagger verificados. Open-Meteo respondió a Retrofit.
- La matriz y los logs verificables están en `documentacion-eft`.

## Revisión pendiente

- Agregar el enlace y la huella del APK después de que Simon genere y verifique personalmente la firma académica.
- Completar la verificación en dispositivo de navegación, Room, cámara, GPS y animaciones, y registrar la evidencia.
- La recuperación de contraseña queda pendiente.
