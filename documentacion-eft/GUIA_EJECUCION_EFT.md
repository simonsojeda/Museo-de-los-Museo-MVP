# Ejecución y comprobaciones EFT

1. Prepara JDK 17, SDK 35 y MySQL según [instalación](GUIA_INSTALACION.md). Abre PowerShell en la raíz.
2. Ejecuta `./scripts/iniciar-backend.ps1 -Base mysql`. Verifica con `./scripts/verificar-backend.ps1 -ConSesionDemo`. Abre Eureka en 8761 y el health del Gateway en 8080.
3. Ejecuta `./scripts/probar-crud-museo.ps1` con datos ficticios. Muestra los estados HTTP y, para persistencia, consulta la ficha en MySQL antes y después de reiniciar catálogo.
4. Inicia Android, entra con los cuatro perfiles y contrasta acciones visibles y respuestas del servidor. Usa Curador para publicar un aviso y editar una ficha, Investigador para fichas y Cliente para favoritos o solicitudes.
5. Repite la navegación por pantallas con [este guion](../docs/VALIDACION_PANTALLAS.md). Prueba cámara, GPS, rotación, permisos denegados, validaciones, cierre de sesión y persistencia Room.
6. Ejecuta `./gradlew.bat :app:testDebugUnitTest :app:verificarCoberturaLogica`. Con dispositivo usa `./scripts/ejecutar-pruebas.ps1 -ConDispositivo`. Para CRUD instrumentado levanta el Gateway en el puerto esperado y sigue los parámetros de `ejecutar-pruebas.ps1`.
7. Genera y verifica el APK con [la guía de firma](GUIA_GENERACION_APK.md). Instala el mismo binario que vas a mostrar. Al terminar, ejecuta `./scripts/detener-backend.ps1`.
