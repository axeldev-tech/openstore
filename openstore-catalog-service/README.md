# openstore-catalog-service

Datos maestros: divisiones, motivos de merma y productos (SKU/EAN).

- **HU:** soporte de HU03
- **Responsable:** Alex Tasilla
- **Puerto local:** 8082
- **Base de datos:** catalog_db

## Arquitectura hexagonal

```
com.openstore.catalog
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

| HU | Qué hay | Qué falta |
|---|---|---|
| Soporte HU03 | `GET /api/catalog/productos?ean=` o `?sku=`, `GET /api/catalog/divisiones`, `GET /api/catalog/divisiones/{id}/motivos`. Datos de prueba en V2. | Tests de integración del adaptador JPA. |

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
