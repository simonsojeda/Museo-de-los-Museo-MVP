# Instalación y ejecución en Windows

## Herramientas

- **JDK 17 completo**, con `java`, `javac` y `jlink`. Las aplicaciones Spring usan Java 17. En Android Studio selecciona ese mismo JDK en **Settings > Build, Execution, Deployment > Build Tools > Gradle > Gradle JDK**.
- **XAMPP con MariaDB** y phpMyAdmin para la instalación de laboratorio. También se puede ejecutar con **MySQL Community Server 8.4 LTS** y Workbench.
- **Android Studio** con **Android SDK Platform 35**, **Android SDK Build-Tools 34.0.0**, Platform Tools y un emulador API 26 o superior. Se recomienda API 35. El asistente Device Manager permite crear un dispositivo virtual.
- **PowerShell** y conexión a Internet para descargar dependencias en el primer arranque. Maven y Gradle se descargan con sus Wrappers. El proyecto puede ejecutarse directamente en Windows.

## XAMPP y phpMyAdmin

1. Abre **XAMPP Control Panel** y arranca **MySQL** y **Apache**. La fila **MySQL** puede iniciar MariaDB. En **SQL** de phpMyAdmin ejecuta `SELECT VERSION();` para comprobar el motor y la versión.
2. Entra a `http://localhost/phpmyadmin/` con una cuenta administradora local. En **Importar**, selecciona [database/init.sql](database/init.sql). Deben aparecer `museo_usuarios`, `museo_catalogo` y `museo_productos`.
3. En **Cuentas de usuario > Agregar cuenta de usuario**, crea `museo_app` para el host exacto `127.0.0.1` con una contraseña propia. Omite privilegios globales. Importa [database/permisos-mariadb.sql](database/permisos-mariadb.sql) desde una cuenta administradora. El nombre del usuario y el host en el archivo deben coincidir con lo que creaste.
4. El script arranca con el perfil `mariadb` y usa `C:\xampp\mysql\bin\mysql.exe` si el cliente SQL no está en PATH. Para otra instalación define `$env:MUSEO_SQL_CLIENT = 'D:\xampp\mysql\bin\mysql.exe'`.
5. Las tablas y el catálogo inicial aparecen al arrancar los servicios. Flyway conserva su historial y Hibernate valida el esquema. Los IDs de demostración utilizados por los QR se mantienen.

Los scripts usan `utf8mb4_unicode_ci`, disponible en ambos motores. El perfil MariaDB usa su propio driver y URL `jdbc:mariadb:`. La ejecución se probó con MariaDB 10.4.32 en Linux. Ejecuta la configuración de XAMPP de tu equipo para comprobar la distribución y el puerto instalados.

Si phpMyAdmin muestra `HY000/2002` con «conexión denegada», comprueba que **MySQL** permanece en verde y usa el puerto que muestra XAMPP. Con el puerto predeterminado, la comprobación es:

```powershell
Test-NetConnection 127.0.0.1 -Port 3306 -InformationLevel Quiet
```

Si devuelve `False` y MySQL se detiene, abre **Logs** en la fila de MySQL y revisa las últimas líneas para identificar la causa. Si XAMPP muestra otro puerto, úsalo en la comprobación y en `MYSQL_PORT`. Si la conexión TCP funciona y phpMyAdmin sigue mostrando `HY000/2002`, comprueba que `host` y `port` en el bloque de tu servidor en `phpMyAdmin/config.inc.php` apuntan a `127.0.0.1` y al puerto comprobado.

## MySQL Server como alternativa

En Workbench ejecuta `database/init.sql`. Crea `museo_app` con host `localhost`, ejecuta `database/permisos.sql` y arranca con `.\scripts\iniciar-backend.ps1 -Base mysql`. Este modo usa MySQL Connector/J. Si ya tienes bases creadas en MySQL, el script `CREATE DATABASE IF NOT EXISTS` conserva las bases y sus datos. Si quieres trasladar datos a MariaDB, exporta e importa los datos de forma controlada y revisa las referencias. La base MariaDB recién configurada recibe sus propias semillas.

## Variables en la sesión PowerShell

Extrae la copia XAMPP y abre PowerShell en la carpeta que contiene `settings.gradle.kts`, `gradlew.bat`, `app`, `backend` y `scripts`. Si Windows devuelve `CommandNotFoundException` al ejecutar el script, comprueba primero la carpeta con `Get-Location` y `Test-Path .\scripts\iniciar-backend.ps1`. Usa la ruta real del JDK 17 instalado. `Read-Host -AsSecureString` evita mostrar las contraseñas mientras las escribes.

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

También puedes abrir cinco terminales con las mismas variables y ejecutar un proyecto por terminal, en el siguiente orden. Para MariaDB, agrega `$env:SPRING_PROFILES_ACTIVE = "mariadb"` a las terminales de los servicios de negocio.

```powershell
# Una línea en cada terminal, desde la raíz
.\backend\eureka-server\mvnw.cmd -f .\backend\eureka-server\pom.xml spring-boot:run
.\backend\ms-usuarios\mvnw.cmd -f .\backend\ms-usuarios\pom.xml spring-boot:run
.\backend\ms-catalogo\mvnw.cmd -f .\backend\ms-catalogo\pom.xml spring-boot:run
.\backend\ms-productos\mvnw.cmd -f .\backend\ms-productos\pom.xml spring-boot:run
.\backend\api-gateway\mvnw.cmd -f .\backend\api-gateway\pom.xml spring-boot:run
```

En Windows, si la política local impide ejecutar los scripts, usa PowerShell permitido por tu equipo o ejecuta los comandos manuales. Si el puerto 8080 está ocupado, revisa qué proceso lo utiliza. El mock histórico usa ese puerto.

## Android Studio

1. Selecciona **File > Open** y abre la raíz que contiene `settings.gradle.kts` y `gradlew.bat`.
2. En **Settings > Build, Execution, Deployment > Build Tools > Gradle**, selecciona el **Gradle JDK 17**. Puedes instalarlo con **Download JDK**. Gradle 8.7 es incompatible con Java 25. Ejecuta **Sync Project with Gradle Files**, luego selecciona el módulo `app` y la variante `debug`.
3. En **Device Manager** inicia el emulador y pulsa **Run**.
4. Usa las cuentas ficticias del [README](README.md). La app va a `http://10.0.2.2:8080/`. En el emulador, `10.0.2.2` representa al equipo anfitrión. El archivo `app/src/debug/res/xml/local_gateway_network.xml` permite HTTP solo para esa dirección.

## APK release firmada

1. Para una distribución real, configura un Gateway accesible por **HTTPS**. Agrega `MUSEO_GATEWAY_URL=https://tu-gateway/` al `gradle.properties` local de Gradle, normalmente `%USERPROFILE%/.gradle/gradle.properties`, y sincroniza. Mantén el `/` final. El valor de fábrica `https://gateway.example.org/` es ilustrativo.
2. En Android Studio elige **Build > Generate Signed Bundle / APK > APK > Next**. Elige el módulo **app**.
3. Selecciona **Create new…** para crear un keystore. Guarda el `.jks` fuera del repositorio, define la contraseña y el alias y completa la información del certificado. Si ya tienes una clave de entrega autorizada, selecciónala.
4. Selecciona la variante **release**, la carpeta de destino y pulsa **Create** o **Finish**. Android Studio mostrará la ruta generada.
5. Confirma el certificado con el ejecutable del SDK.

```powershell
& "$env:ANDROID_HOME\build-tools\34.0.0\apksigner.bat" verify --verbose --print-certs 'C:\Ruta\app-release.apk'
```

Para una **demostración firmada dentro del emulador**, elige la variante separada **localDemo** en el paso 4. Esa variante apunta al Gateway local y habilita HTTP solamente para `10.0.2.2`. `release` utiliza HTTPS. Guarda el keystore, alias y contraseñas fuera de Git. El APK debug usa la firma de desarrollo de Android.

## Firma desde Gradle con tu keystore

También puedes definir las cuatro variables `MUSEO_KEYSTORE_FILE`, `MUSEO_KEY_ALIAS`, `MUSEO_KEYSTORE_PASSWORD` y `MUSEO_KEY_PASSWORD` en una sola sesión local. Lee las dos contraseñas con `Read-Host -AsSecureString` y conviértelas en memoria como en la sección MySQL. Usa una ruta absoluta al archivo fuera del proyecto.

```powershell
.\gradlew.bat :app:assembleRelease
# Para la demostración con Gateway local en el emulador:
.\gradlew.bat :app:assembleLocalDemo
```

Con el keystore autorizado configurado, verifica la APK antes de instalarla. Si el profesor solicita el archivo JKS, acuerda un canal privado y protegido con él. Conserva la contraseña en un canal separado.
