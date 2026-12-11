# OpenStore: plantilla base del proyecto (IS303)

Sistema de gestión operativa de tiendas para el sector retail. Un solo repositorio con 6 microservicios, una librería común, la infraestructura local y el frontend. Cada microservicio se compila, se prueba y se despliega por separado; solo comparten el repositorio.

| Carpeta | Contenido | Responsable |
|---|---|---|
| `openstore-commons` | Librería común: errores RFC 9457, seguridad JWT, cliente REST con timeout y reintento | Alex Tasilla |
| `openstore-infra` | Docker Compose local y de producción, PostgreSQL 17 (una base por servicio), Nginx, scripts de build y despliegue | Alex Tasilla |
| `openstore-auth-service` | Login con tienda activa y JWT (base técnica); HU01 y HU02 por completar | Onil Verano |
| `openstore-catalog-service` | Productos por EAN/SKU, divisiones y motivos (listo) | Alex Tasilla |
| `openstore-waste-service` | **HU03 (referencia), HU04 y HU05 completas**; HU11 con contrato | Alex Tasilla, Angel Esteban (HU11) |
| `openstore-inventory-service` | Stock y movimientos para HU05 listos; HU06 con contrato | Onil Verano |
| `openstore-replenishment-service` | Contratos de HU07, HU08 y HU09 | Mario Andia |
| `openstore-indicators-service` | Contrato de HU10 | Angel Esteban |
| `openstore-web` | Angular 22: login, menú por rol, HU03 y bandeja HU04/HU05 completas; rutas del resto | Todos |

## Qué hay y qué falta

- **Hecho:** arquitectura hexagonal en los 6 servicios, migraciones Flyway con el modelo de datos del informe, datos de prueba, seguridad JWT, CI con GitHub Actions (un job por servicio), Docker Compose, Nginx y frontend base.
- **Patrón de referencia:** HU03 Registrar merma, de punta a punta (dominio → caso de uso → adaptadores → tests → pantalla Angular).
- **Funcionalidades completas:** login, HU03 registrar merma y HU04/HU05 bandeja (validar y aprobar con descuento de stock en inventory-service).
- **Despliegue:** backend en AWS EC2 con Docker Compose y frontend en Vercel. Paso a paso en `openstore-infra/DESPLIEGUE.md`.
- **Pendiente por responsable:** cada README de servicio tiene una tabla "Qué hay / Qué falta", y cada caso de uso pendiente es una interfaz en `application/port/in` con sus criterios de aceptación en el Javadoc (`TODO(HUxx)`).

## Cómo trabajar

1. Clonar el repositorio y abrir la **carpeta raíz** en IntelliJ. El `pom.xml` de la raíz carga commons y los 6 servicios de una vez. Configurar el JDK 21 en *File → Project Structure*.
2. Partir siempre de `develop` y crear una rama por HU: `feature/HU07-limites-stock`.
3. Tocar solo la carpeta del servicio propio y su ruta en `openstore-web`. Si hace falta cambiar `openstore-commons` o `openstore-infra`, avisar al grupo antes.
4. Seguir el patrón de HU03 (`openstore-waste-service`): mismo orden de paquetes, mismos nombres, tests unitarios del dominio y del servicio, y una prueba de integración `*IT`.
5. Abrir un Pull Request hacia `develop`. El CI debe pasar en verde antes de hacer merge.

Commits con prefijo: `feat:`, `fix:`, `test:`, `docs:`, `chore:`.

## Compilar y ejecutar

```bash
mvn verify                          # desde la raíz: compila commons y los 6 servicios, con tests
mvn verify -pl openstore-waste-service -am   # solo un servicio (y lo que necesita)
```

Para levantar todo en local, ver `openstore-infra/README.md`.

## Versiones

Java 21 · Spring Boot 4.1.2 · PostgreSQL 17 · Angular 22 · Vitest · Testcontainers · JaCoCo.

> **Nota para el informe:** Angular 22 trae Vitest como ejecutor de pruebas por defecto. El informe del Hito 1 menciona Jest; conviene cambiarlo por Vitest en el Hito 2.
