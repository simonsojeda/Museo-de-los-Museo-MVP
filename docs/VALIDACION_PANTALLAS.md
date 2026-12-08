# Validación de las 15 pantallas

Fuente común: `app/src/main/java/cl/duoc/museodelosmuseos/ui/MuseoApp.kt`. La auditoría de navegación se hizo leyendo las rutas. Las suites indicadas se compilan para Android. El estado de ejecución se documenta en [PRUEBAS.md](../PRUEBAS.md).

| Pantalla | Ruta o perfil | Comprobación pendiente en Android |
|---|---|---|
| Bienvenida | Pública | Botones a login/registro, transición animada y retorno desde registro. |
| Login | Pública | Credenciales correctas e incorrectas, selección de los tres roles y giro durante edición. Hay Compose UI Test de rol y validaciones. |
| Registro | Pública | Datos válidos, datos inválidos, correo duplicado y alta en perfil Cliente. Hay Compose UI Test. |
| Dashboard | Tres perfiles | Acciones visibles por rol, avisos, navegación por pestañas, estado de listas vacías. |
| Mapa | Tres perfiles | Mosaicos OSM, filtros, marcadores, ubicación concedida/denegada y alta visible para Admin/Investigador. |
| Ficha de museo | Tres perfiles | Favorito con Cliente, validación y guardado con Admin/Investigador, carga/error/reintento de Open-Meteo. Hay pruebas Compose de edición y clima. |
| Escáner | Tres perfiles | Cámara, permiso, QR manual y cancelación. |
| Resultado QR | Tres perfiles | Código válido abre entidad, inválido muestra estado de error. Ambos tienen prueba Compose. |
| Catálogo | Tres perfiles | Filtros, búsqueda, estado vacío y gestión visible al Administrador. Hay Compose UI Test. |
| Detalle de producto | Tres perfiles | Stock agotado, suma al carrito para Cliente, edición de artículos para Administrador. |
| Favoritos | Cliente | Agregar, eliminar, lista vacía y aislamiento de cuentas. |
| Carrito | Cliente | Cambiar cantidad, quitar, producto ausente, cuatro zonas y cotizador exprés. La regla se ejecuta en JVM. |
| Solicitudes | Tres perfiles | Historial y filtros por estado. Admin gestiona el estado. Cliente e Investigador consultan sus registros. |
| Notificaciones | Tres perfiles | Avisos remotos, prueba local, permiso Android y publicación desde Administrador. |
| Perfil | Tres perfiles | Nombre, preferencias, cierre y restauración de sesión, historial QR por cuenta. |

## Recorrido reproducible de CRUD

1. Arranca MariaDB/XAMPP y los servicios. Abre phpMyAdmin con la tabla `museo_catalogo.museos` y ejecuta `SELECT id, name, city FROM museo_catalogo.museos ORDER BY id DESC;`.
2. En Android Studio ejecuta `debug`. Inicia sesión como Investigador, entra a **Mapa > Agregar ficha** y registra una ficha temporal. Comprueba que aparece el mensaje de confirmación después del HTTP 201 y compara el ID y el nombre en SQL.
3. Abre la ficha por su marcador o escanea manualmente `MUSEO:<id>` desde el escáner. Edita la ciudad, guarda y compara la consulta GET y los datos en la ficha. Provoca un fallo de red antes de reenviar el formulario y comprueba que sigue abierto. Recupera la conexión y vuelve a intentar solo si el servidor no confirmó la operación.
4. Reinicia Spring Boot y MariaDB. Inicia sesión y abre otra vez la ficha. Comprueba que conserva la ciudad editada. Elimínala desde la ficha y revisa el GET 404 y la ausencia de la fila. Usa únicamente tu registro temporal.
5. Durante la defensa muestra el bloque del clima, pulsa **Actualizar clima** y compara campos, unidades y coordenadas con la consulta real de Open-Meteo. Desactiva temporalmente la conexión del emulador y comprueba el mensaje de error.
