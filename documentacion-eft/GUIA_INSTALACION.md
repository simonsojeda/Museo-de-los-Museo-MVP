# Instalación en Windows

## Requisitos

- JDK 17 completo, Android Studio, Android SDK Platform 35, Build-Tools 34.0.0 y Platform Tools.
- MySQL Community Server 8.4 y, opcionalmente, Workbench. MySQL escucha por defecto en 3306.
- PowerShell e Internet para resolver dependencias con Gradle y Maven Wrapper.

## Preparar MySQL

1. Abre la conexión local de administración y ejecuta `SELECT VERSION(), @@version_comment;` para confirmar el motor y puerto.
2. Ejecuta [database/init.sql](../database/init.sql) con una cuenta administradora.
3. Crea `museo_app` para `localhost` con una contraseña propia y aplica [database/permisos.sql](../database/permisos.sql). Si el servidor resuelve la conexión con otro host, haz coincidir el host del usuario y de los GRANT.
4. Comprueba que el cliente `mysql` esté en PATH o define `MUSEO_SQL_CLIENT` con la ruta al ejecutable. El script usa MySQL Connector/J. Flyway crea las tablas y aplica las semillas, luego Hibernate valida el esquema.

## Variables en la sesión PowerShell

Extrae el ZIP del proyecto y abre PowerShell en la carpeta que contiene `settings.gradle.kts`, `gradlew.bat`, `app`, `backend` y `scripts`. Si Windows devuelve `CommandNotFoundException` al ejecutar el script, comprueba primero la carpeta con `Get-Location` y `Test-Path .\scripts\iniciar-backend.ps1`. Usa la ruta real del JDK 17 instalado. `Read-Host -AsSecureString` evita mostrar las contraseñas mientras las escribes.

```powershell
$jdk = (Read-Host 'Pega la ruta de la carpeta del JDK 17').Trim().Trim('"')
if (-not (Test-Path -LiteralPath (Join-Path $jdk 'bin\javac.exe') -PathType Leaf)) {
    throw 'La carpeta indicada debe contener bin\javac.exe.'
}
$env:JAVA_HOME = $jdk
& "$env:JAVA_HOME\bin\javac.exe" -version
$env:MYSQL_HOST = '127.0.0.1'
$env:MYSQL_PORT = '3306'
$env:MYSQL_USER = 'museo_app'

$env:MYSQL_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'Contraseña de museo_app' -AsSecureString)).Password
$env:MUSEO_DEMO_PASSWORD = [Net.NetworkCredential]::new('', (Read-Host 'Contraseña para las cuentas ficticias' -AsSecureString)).Password

$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
$rng.Dispose()
$env:MUSEO_JWT_SECRET = [Convert]::ToBase64String($bytes)
```

Usa una contraseña de demostración de 8 caracteres como mínimo y 72 bytes UTF-8 como máximo. El secreto JWT debe ser compartido por los tres servicios de negocio y tener al menos 32 bytes. Las variables duran lo que dure la sesión y pasan a los procesos que arranca el script. Generar otro secreto invalida las sesiones anteriores. Conserva los valores en un gestor local si quieres reutilizarlos entre terminales.

## Arranque y parada

```powershell
.\scripts\iniciar-backend.ps1
.\scripts\verificar-backend.ps1 -ConSesionDemo
.\scripts\probar-crud-museo.ps1
.\scripts\detener-backend.ps1
```

La prueba CRUD requiere `MUSEO_DEMO_PASSWORD` y trabaja con una ficha temporal. Muestra los códigos HTTP, vuelve a leer tras cada cambio y elimina la ficha al terminar.

El arranque comprueba Java, los tres accesos SQL y los puertos. Empaqueta los proyectos y levanta Eureka, usuarios, catálogo, productos y Gateway. Registra PID y hora de inicio en `.backend-run/`, donde quedan los logs. Usa `-SinCompilar` si ya empaquetaste la misma versión. La parada actúa sobre los procesos registrados de este proyecto.

También puedes abrir cinco terminales con las mismas variables y ejecutar un proyecto por terminal, en el siguiente orden.

```powershell
# Una línea en cada terminal, desde la raíz
.\backend\eureka-server\mvnw.cmd -f .\backend\eureka-server\pom.xml spring-boot:run
.\backend\ms-usuarios\mvnw.cmd -f .\backend\ms-usuarios\pom.xml spring-boot:run
.\backend\ms-catalogo\mvnw.cmd -f .\backend\ms-catalogo\pom.xml spring-boot:run
.\backend\ms-productos\mvnw.cmd -f .\backend\ms-productos\pom.xml spring-boot:run
.\backend\api-gateway\mvnw.cmd -f .\backend\api-gateway\pom.xml spring-boot:run
```

En Windows, si la política local impide ejecutar los scripts, usa PowerShell permitido por tu equipo o ejecuta los comandos manuales. Si el puerto 8080 está ocupado, revisa qué proceso lo utiliza.

## Android Studio

1. Selecciona **File > Open** y abre la raíz que contiene `settings.gradle.kts` y `gradlew.bat`.
2. En **Settings > Build, Execution, Deployment > Build Tools > Gradle**, selecciona el **Gradle JDK 17**. Puedes instalarlo con **Download JDK**. Gradle 8.7 es incompatible con Java 25. Ejecuta **Sync Project with Gradle Files**, luego selecciona el módulo `app` y la variante `debug`.
3. En **Device Manager** inicia el emulador y pulsa **Run**.
4. Usa las cuentas ficticias del [README](../README.md). La app va a `http://10.0.2.2:8080/`. En el emulador, `10.0.2.2` representa al equipo anfitrión. El archivo `app/src/debug/res/xml/local_gateway_network.xml` permite HTTP solo para esa dirección.

Firma y variantes en [la guía APK](GUIA_GENERACION_APK.md).
