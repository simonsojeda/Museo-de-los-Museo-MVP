# Generación del APK firmado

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

## Evidencia que genera Simon

1. Abre **Build → Generate Signed Bundle / APK → APK** y selecciona **Create new** para crear personalmente un JKS académico exclusivo.
2. Guarda la llave fuera del repositorio. Configura un Gateway HTTPS alcanzable para `release`. Si la evaluación se hace con backend local y emulador estándar, la variante firmada `localDemo` usa `10.0.2.2:8080`.
3. Guarda capturas del asistente y del archivo generado. Oculta contraseñas y datos de la llave privada. Ejecuta `apksigner verify --verbose --print-certs` y conserva la huella SHA-256 pública. Instala y prueba ese mismo APK.
4. Acuerda con el docente el canal privado para el JKS académico si lo solicita la pauta. Usa un canal separado para la contraseña. Guarda una copia de la llave en tu respaldo protegido.
5. Cuando apruebes ese binario, enlázalo desde el README y adjúntalo a la publicación o entrega autorizada. El APK de esta compilación sin firma sirve para comprobar ensamblado.
