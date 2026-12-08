# Auditoría de la entrega DSY1105

## Base y preservación

| Remoto | Ramas y commits de partida |
|---|---|
| `simonsojeda/Museo-de-los-Museo-MVP` | `main` y `eval3-microservicios` en `e12f904`. |
| `simonsojeda/museo-de-los-museos-xampp` | `main` en `152ad03`, `backend-xampp` en `1a75a4e`. `main` incorpora esa rama con el mismo árbol de archivos. |
| Copia local de auditoría previa | `desarrollo-eft-final` en `e12f904` con documentación EFT sin confirmar. Respaldo independiente antes de la integración. |

La versión de `152ad03` contiene Android conectado, cinco Maven, documentación y pruebas adicionales. Las historias de los repositorios no compartían ancestro. El merge local `6adc82a` conserva ambos padres y reprodujo el árbol de `152ad03` exactamente antes de introducir cambios EFT. `eft-final` se creó a partir de `development`. La rama oficial `main` continúa en la revisión original. El commit histórico `f5805b2` no estaba en las referencias disponibles.

Se guardaron espejos, bundles verificados y la copia de trabajo previa en el respaldo privado del entorno. El PDF del encargo se conserva como adjunto privado. La pauta oficial separada de defensa no se recibió, por lo que la guía de estudio se apoya en las indicaciones de defensa del PDF del encargo y en el código.

## Límites de la revisión

La persona que publica y abre el PR es Simon Ojeda. El cierre exacto de AVA no pudo comprobarse desde este entorno. Confirma el plazo antes de publicar la primera vez y conserva el historial de las ramas. La firma académica también se genera personalmente por Simon.

Consulta [resultados](INFORME_PRUEBAS_UNITARIAS.md), [rúbrica](MATRIZ_CUMPLIMIENTO_EFT.md) e [instalación](GUIA_INSTALACION.md). El paquete lleva Android y los cinco proyectos Maven en el repositorio oficial para la entrega solicitada. Cada Maven se ejecuta por separado desde `backend/`.
