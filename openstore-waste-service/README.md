# openstore-waste-service

Mermas: registro, validación, aprobación e historial.

- **HU:** HU03, HU04, HU05, HU11
- **Responsable:** Alex Tasilla (HU03-HU05), Angel Esteban (HU11)
- **Puerto local:** 8083
- **Base de datos:** waste_db

## Arquitectura hexagonal

```
com.openstore.waste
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
| **HU03** | **Implementación de referencia completa:** dominio, caso de uso, adaptador web, JPA, cliente a catalog-service, tests unitarios e integración. | — |
| **HU04** | **Completa:** `Merma.validar()` / `rechazarEnValidacion()`, `ValidarMermaService`, `PATCH /{id}/validar` y `/{id}/rechazar`, historial y auditoría (`validado_por`), tests unitarios e integración. | — |
| **HU05** | **Completa:** `Merma.aprobar()` / `rechazarEnAprobacion()`, `AprobarMermaService` (descuenta stock antes de guardar; 503 sin cambios parciales), `InventarioRestAdapter`, `PATCH /{id}/aprobar`, 409 por concurrencia, tests con inventory caído. | — |
| Bandeja | **Completa:** `GET /api/waste/mermas?estado=` y `GET /api/waste/mermas/{id}` (`ConsultarMermasUseCase`). | — |
| HU11 | Contrato `ConsultarHistorialMermaUseCase`; el historial ya se escribe al registrar (HU03). | Consulta, controlador, tests. (Angel) |
| HU10 (contrato) | — | `GET /api/waste/mermas/resumen` para indicators-service. (Alex + Angel) |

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
