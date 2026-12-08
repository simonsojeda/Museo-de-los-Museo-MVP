# API Gateway

Puerto local `8080`. Entrada de Android. Las rutas de usuarios, catálogo y productos se resuelven mediante Eureka. Verifica `/actuator/health`.

Con JDK 17, ejecuta `.\mvnw.cmd -B package` desde este módulo para verificar y empaquetar. Arranca en el orden y con las variables de la [guía backend](../README.md). Las rutas se consultan en el [contrato HTTP](../../documentacion-eft/ENDPOINTS_BACKEND.md).
