# openstore-indicators-service

Dashboard de mermas (consulta el resumen de waste-service; sin base de datos propia).

- **HU:** HU10
- **Responsable:** Angel Esteban
- **Puerto local:** 8086
- **Base de datos:** ninguna

## Arquitectura hexagonal

```
com.openstore.indicators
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
| HU10 | Contrato `ConsultarDashboardMermasUseCase` y puerto `WastePort`. | Servicio, adaptador REST, controlador, tests con datos conocidos. (Angel) |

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
