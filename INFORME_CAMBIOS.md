# Informe de auditoría y cambios

**DSY1105 · Evaluaciones 4 y 5 · 29 de noviembre de 2026**

Base `a84fc78`. La preparación se realizó en `preparacion-auditoria-eval4-eval5` y se verificó un respaldo del historial en `respaldo-a84fc78`. El ZIP previo coincidía con los archivos versionados de la base. [Matriz de auditoría](MATRIZ_AUDITORIA.md)

| Hallazgo | Cambio |
|---|---|
| El SQL de instalación usaba una collation exclusiva de MySQL 8 y no existía el perfil XAMPP | SQL portable, permisos MariaDB y Connector/J de MariaDB en los tres servicios. El script PowerShell detecta el cliente SQL y elige el perfil. |
| El formulario de museo se cerraba antes de recibir confirmación | Se conservaron los campos, se añadió validación por campo y el formulario cierra con confirmación del Gateway. Se realiza el GET posterior y se distingue una escritura confirmada de una relectura que falla. |
| Open-Meteo no estaba en el ZIP auditado | Retrofit HTTPS separado, DTO y bloque de clima con temperatura, humedad, unidades, hora, carga, error y refresco. |
| El proyecto medía pruebas aprobadas sin cobertura | Se añadieron pruebas de repositorio, clima, ViewModel, reglas y cifrado. Se mide la lógica con JaCoCo y se comprueba el umbral del 80%. |
| La firma solo se documentaba desde el IDE | Gradle acepta un keystore autorizado mediante variables locales. Se mantienen separadas las variantes HTTPS y local de demostración. |
| La defensa carecía de ejercicios y faltaron las rúbricas oficiales | Matriz provisional, guion de 15 minutos, tres ejercicios de modificación y repaso temático. |

Se verificaron MariaDB 10.4.32, cinco procesos Spring, Feign, CRUD HTTP y SQL y persistencia con reinicio del servidor de base y de Spring. También se verificó el perfil alternativo en MySQL 8.4.7 mediante el cliente Retrofit compilado en JVM. Se ejecutaron 38 pruebas JVM con **96,61% de cobertura de líneas** del alcance lógico. Los APK de instrumentación, debug y variantes release sin firma se verificaron como artefactos de compilación. [Detalle y resultados](PRUEBAS.md)

Quedan pendientes el contraste con los documentos oficiales, la ejecución en Android de las suites instrumentadas, la instalación y firma con la clave que autorices, y la repetición de los pasos con XAMPP en Windows. La consulta a GitHub y Trello se hizo en lectura y los commits de preparación se guardan localmente.
