# Auditoría previa · 29 de noviembre de 2026

Base auditada: `a84fc78`, rama local `eval3-microservicios`, coincidente con los 132 archivos del ZIP anterior salvo normalización de finales de línea. El remoto tiene `main` y `eval3-microservicios` en `e12f904`. La copia de preparación se apoya en `respaldo-a84fc78`. El historial observado contiene tres commits con identidades de Simon/simonsojeda y un commit de Codex. Las identidades, por sí solas, no acreditan trabajo individual del equipo. El repositorio contiene exportaciones y plantillas bajo `trello/`.

## Documentos disponibles

Revisados: ZIP `MuseoDeLosMuseos-eval3.zip`, informe y trazabilidad del propio proyecto, fuentes y evidencia del 24 de noviembre. No se encontraron `074 Control 3 - ENCARGO 06% (Evaluación 4)(1).pdf`, `075 Control 3 - DEFENSA 24_ (Evaluación 5).pdf`, `068 Guía 14 Consumiendo una API REST.docx`, `071 Guía 15 Pruebas unitarias e instrumentadas.docx`, `069 Diapo Pruebas Unitarias en Aplicaciones Móviles(1).pdf`, `076 CONTROL 3- Aprende este Quiz para tu Defensa Individual.docx`, `101 Fuente Ejemplo SQLite.rar`, `102 Fuente Ejemplo Formularios.rar` ni retroalimentación original del profesor. La matriz se basa en el encargo del estudiante. El 40% de IE 3.1.3 y el umbral de cobertura del 80% provienen de ese encargo. El 80% es un umbral de cobertura, no una ponderación.

| Requisito | Ponderación | Archivo o componente | Estado actual | Deficiencia | Corrección propuesta | Evidencia necesaria |
|---|---|---|---|---|---|---|
| E4 · Android Kotlin, Compose y MVVM | Sin pauta adjunta | `app/build.gradle.kts`, `MuseoApp.kt`, `MuseoViewModel.kt` | Cumple con evidencia | Compilación anterior, sin recorrido instalado | Conservar versiones y verificar compilación nueva | Gradle y ejecución Android |
| E4 · Cinco Spring Boot, Eureka, Gateway y Feign | Sin pauta adjunta | Cinco `pom.xml`, cinco `application.yml`, `ProductosClient.java` | Cumple con evidencia | La ejecución anterior usó MySQL | Repetir en MariaDB y comprobar caída y recuperación de Feign | Eureka, OpenAPI y respuestas HTTP |
| E4 · Persistencia y XAMPP | Sin pauta adjunta | `database/*.sql`, migraciones Flyway y JPA | Parcialmente implementado | JDBC MySQL y collation específica 0900 | Usar driver y perfil MariaDB, conservar MySQL | Reinicio de servicios y servidor SQL |
| E4 · Retrofit y CRUD de museos | Sin pauta adjunta | `Api.kt`, repositorio, ViewModel y formularios | Parcialmente implementado | HTTP anterior desde el anfitrión, interfaz cierra formulario antes del resultado y no relee la ficha | Validación completa, conservar formulario fallido y releer desde servidor | GET/POST/PUT/DELETE y GET posterior, estado Compose y SQL |
| E4 · API externa Open-Meteo | Sin pauta adjunta | Fuentes Android | No implementado | Ausencia de endpoint, DTO y UI meteorológica | Integrar en la ficha existente con Retrofit y estados | Respuesta real y pruebas del contrato y la pantalla |
| E4 · 15 pantallas y tres roles | Sin pauta adjunta | Navegación Compose y seguridad de servicios | Implementado pero no verificado | Sin trazas de las 15 pantallas, cámara, mapa ni rotación | Auditoría por pantalla y pruebas de los flujos críticos | APK en emulador y registro por perfil |
| E4 · Room y recursos nativos | Sin pauta adjunta | `Models.kt`, `MainActivity.kt` y navegación | Implementado pero no verificado | Cache e historial QR sin prueba de persistencia en dispositivo | Conservar Room, documentar prueba instrumentada | Lecturas tras reinicio y pruebas de permisos |
| E4 · Pruebas y cobertura | Sin pauta adjunta | `app/src/test`, `app/src/androidTest` | Parcialmente implementado | 15 JVM aprobadas antes, 4 instrumentadas solo compiladas, sin cobertura ni suite de repositorio | JaCoCo y pruebas sobre toda la lógica escrita a mano | JUnit, JaCoCo ≥80% y resultado de Compose |
| E4 · Release firmado e instalado | Sin pauta adjunta | Variantes `release`, `localDemo`, `INSTALACION.md` | Parcialmente implementado | Se verificó firma debug. Falta keystore autorizada y dispositivo | Parametrizar firma y probar variantes | `apksigner` sobre release y prueba de instalación |
| E4/E5 · Colaboración GitHub y Trello | Sin pauta adjunta | Git local y exportaciones `trello/` | No verificable con los archivos disponibles | Sin evidencia de todos los aportes ni de tablero activo | Registrar IDs y fuentes reales | Historial con autores y tarjetas reales |
| E5 · Demostración de arquitectura, CRUD y pruebas | Sin pauta adjunta | `GUIA_DEFENSA.md` | Parcialmente implementado | Falta guion de 15 minutos y Open-Meteo | Cronometrar la secuencia y enlazar evidencia | Ensayo individual |
| E5 · IE 3.1.3 modificación funcional | 40%, según encargo | `GUIA_DEFENSA.md` | Parcialmente implementado | No hay tres ejercicios reproducibles | Añadir cambio Compose, regla y endpoint con pruebas | Ensayo y diffs |
| E5 · Cuestionario oficial | Sin pauta adjunta | Guía de defensa | No verificable con los archivos disponibles | Documento de 100 preguntas ausente | Resumen temático explícitamente independiente | Contraste con cuestionario oficial |

## Revisión de GitHub y Trello

En el tablero [Museo_appMovil](https://trello.com/b/WLWXs7FH/museoappmovil) se observaron 20 tarjetas distribuidas en Hecho (3), Por hacer (13), En proceso (2) y En revisión (2). La actividad reciente disponible corresponde al MVP. Las tarjetas visibles en Hecho tratan configuración Android, sesión/dashboard y catálogo. La consulta al tablero y al remoto fue de lectura. Las dos tarjetas de documentación y publicación no tenían archivos adjuntos. Los registros encontrados acreditan que existe seguimiento, pero no permiten atribuir individualmente el trabajo de cada integrante ni vincular toda esta auditoría con tarjetas completadas.

```powershell
git status --short --branch
git log --oneline --all
git shortlog -sne --all
```

## Cumplimiento al cierre de la preparación

Los estados se aplican a los requisitos del encargo disponibles. Los indicadores y ponderaciones completos de las rúbricas oficiales siguen **No verificables con los archivos disponibles**.

| Requisito | Ponderación | Archivo o componente | Estado actual | Deficiencia | Corrección aplicada | Evidencia necesaria o disponible |
|---|---|---|---|---|---|---|
| E4 · Arquitectura Android | Sin pauta adjunta | `app`, Compose, MVVM y Retrofit | Cumple con evidencia | Revisión visual pendiente | Integración, formulario y clima conservan las rutas originales | Compilaciones Android y JUnit |
| E4 · Spring Boot, Eureka, Gateway y Feign | Sin pauta adjunta | Cinco proyectos | Cumple con evidencia | Windows por repetir | Se conservan nombres y puertos y se verifica catálogo dependiente de productos | Maven, Eureka y pruebas HTTP |
| E4 · Persistencia MariaDB | Sin pauta adjunta | SQL, Flyway y perfiles `mariadb` | Cumple con evidencia | Montaje XAMPP se verifica por separado | MariaDB JDBC y SQL portable | MariaDB 10.4.32, CRUD y reinicio completo |
| E4 · XAMPP en Windows | Sin pauta adjunta | `INSTALACION.md`, phpMyAdmin y PowerShell | Implementado pero no verificado | El entorno disponible es Linux | Procedimiento de instalación, permisos y arranque | Repetir arranque con XAMPP y phpMyAdmin |
| E4 · CRUD desde Android | Sin pauta adjunta | `MuseoViewModel.kt`, formularios y repositorio | Parcialmente implementado | Falta ejecución en Android instalado | Validación, confirmación y GET posterior. Test Android real preparado. | Gateway y SQL comprobados. Pendiente Android. |
| E4 · Open-Meteo | Sin pauta adjunta | `OpenMeteo.kt`, `WeatherViewModel.kt`, ficha | Parcialmente implementado | Falta visualizarlo en dispositivo | Retrofit independiente, datos de la API, actualización y errores | HTTPS real con el cliente Retrofit JVM, tests JVM y Compose compilado |
| E4 · 15 pantallas y recursos nativos | Sin pauta adjunta | `MuseoApp.kt`, `MainActivity.kt`, Room | Implementado pero no verificado | Falta ejecución de pantalla, cámara, mapa y rotación | Rutas conservadas y nuevas pruebas instrumentadas | Guion por pantalla y APK de instrumentación |
| E4 · 80% de lógica Android | Umbral, no ponderación | JaCoCo y 38 pruebas JVM | Cumple con evidencia | Instrumentación fuera de esta métrica | Control reproducible al 80% de líneas | 96,61%, HTML y XML |
| E4 · APK release firmado e instalado | Sin pauta adjunta | Gradle y `INSTALACION.md` | Parcialmente implementado | Falta JKS autorizada e instalación | `release` y `localDemo` compilan. Firma parametrizada. | Firma debug comprobada. Firma de entrega pendiente. |
| E4/E5 · Git y Trello | Sin pauta adjunta | Historial local, ramas remotas, tablero | Parcialmente implementado | Falta evidencia individual completa y vínculo con la auditoría | Registro de solo lectura del estado observado | Git y 20 tarjetas encontradas |
| E5 · Guion de defensa | Sin pauta adjunta | `GUIA_DEFENSA.md` | Cumple con evidencia | Ensayo oral del estudiante pendiente | Demostración detallada por minuto | Documento |
| E5 · IE 3.1.3 modificación funcional | 40%, según encargo | Tres ejercicios en `GUIA_DEFENSA.md` | Parcialmente implementado | Falta ensayo individual y rúbrica oficial | Prácticas de Compose, cotización y validación de endpoint | Archivos, comandos y resultados esperados documentados |
| E5 · Cuestionario oficial | Sin pauta adjunta | Temario en `GUIA_DEFENSA.md` | No verificable con los archivos disponibles | Falta cuestionario | Repaso temático de la versión actual | Contrastar con el archivo docente |
