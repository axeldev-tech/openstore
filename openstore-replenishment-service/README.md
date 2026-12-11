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

## Implementación completada

| HU | Qué hay | Qué falta |
|---|---|---|
| HU07 | Límites mínimos y máximos de stock. Validaciones de dominio, servicio, controlador REST, persistencia JPA y migración Flyway V2. | Verificar cobertura JaCoCo >= 95%. |
| HU08 | Generación de sugerencias de reposición por stock bajo. Servicio, controlador REST y registro de alertas. Integración con el repositorio de solicitudes. | Verificar cobertura JaCoCo >= 95%. |
| HU09 | Gestión de solicitudes de reposición. Dominio, servicio, controlador REST, DTO, persistencia JPA y migración Flyway V3. | Verificar cobertura JaCoCo >= 95%. |

### Pruebas implementadas

- **HU07:** LimiteStockTest, DefinirLimitesServiceTest, LimiteStockControllerTest, LimiteStockRequestTest y LimiteStockEntityTest.
- **HU07 - Integración:** LimiteStockIT.
- **HU08:** GenerarSugerenciaServiceTest.
- **HU09:** GestionarSolicitudServiceTest.

### Estado de integración

- HU07: Pull Request #2 fusionado en develop.
- HU08 y HU09: Pull Request #3 fusionado en develop.
- CI de ambos Pull Requests: 7 de 7 verificaciones aprobadas.
- Cobertura JaCoCo: pendiente de confirmar el cumplimiento de la meta del 95%.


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
