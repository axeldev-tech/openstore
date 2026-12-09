# openstore-replenishment-service

Mínimos y máximos, solicitud de reposición sugerida y su aprobación.

- **HU:** HU07, HU08, HU09
- **Responsable:** Mario Andia
- **Puerto local:** 8085
- **Base de datos:** replenishment_db

## Arquitectura hexagonal

```
com.openstore.replenishment
├── domain
│   ├── model                         # reglas de negocio (Java puro)
│   └── exception                     # errores de dominio
├── application
│   ├── port/in                       # un caso de uso por HU
│   ├── port/out                      # persistencia y otros servicios
│   └── service                       # implementación de los casos de uso
└── infrastructure
    ├── adapter/in/web                # controladores REST + DTOs
    ├── adapter/out/persistence       # JPA
    ├── adapter/out/rest              # clientes hacia otros servicios
    └── config
```

**Regla de dependencias:** `infrastructure → application → domain`. El dominio no importa nada de Spring ni de JPA.

**Implementación de referencia:** HU03 Registrar merma en `openstore-waste-service`. Copiar el mismo patrón:
controlador → caso de uso (puerto de entrada) → dominio → puertos de salida → adaptadores.

## Contratos y tareas pendientes

| HU | Qué hay | Qué falta (responsable) |
|---|---|---|
| HU07 | Contrato `DefinirLimitesUseCase` y tabla con CHECK máx ≥ mín. | Implementación y tests. (Mario) |
| HU08 | Contrato `GenerarSugerenciaUseCase` (recibe `POST /api/replenishment/alertas-stock`). | Implementación y tests. (Mario) |
| HU09 | Contrato `GestionarSolicitudUseCase`. | Implementación y tests. (Mario) |

## Cómo ejecutar

```bash
# 1. Instalar la librería común (una sola vez, o cuando cambie)
cd ../openstore-commons && mvn install

# 2. Base de datos local (desde openstore-infra)
docker compose up -d postgres

# 3. Ejecutar el servicio
mvn spring-boot:run
```

## Pruebas

```bash
mvn test      # unitarias (JUnit 5 + Mockito)
mvn verify    # + integración *IT con Testcontainers (requiere Docker) + reporte JaCoCo en target/site/jacoco
```

Meta del curso: cobertura ≥ 95 %.

## Convenciones

- `tiendaId` y `usuarioId` se leen del JWT con `CurrentUser.get()`, nunca del cuerpo de la petición.
- Errores: lanzar excepciones de `openstore-commons`; `GlobalExceptionHandler` responde ProblemDetail (RFC 9457).
- Permisos por rol con `@PreAuthorize("hasRole('SUPERVISOR')")`.
- Cambios de esquema solo con Flyway (`src/main/resources/db/migration/V{n}__descripcion.sql`). Nunca `ddl-auto: update`.
- Ramas GitFlow: `feature/HUxx-descripcion` → PR a `develop`.
