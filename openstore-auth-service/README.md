# openstore-auth-service

Login con tienda activa, menú por rol y emisión del JWT.

- **HU:** HU01, HU02
- **Responsable:** Onil Verano
- **Puerto local:** 8081
- **Base de datos:** auth_db

## Arquitectura hexagonal

```
com.openstore.auth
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
| Base técnica | `POST /api/auth/login` emite el JWT (usuario, tienda activa y rol). Usuarios, tiendas, roles y menú cargados con Flyway (V2). | — |
| HU01 | Login básico funcionando. | Bloqueo tras 5 intentos fallidos (15 min, columnas `intentos_fallidos` y `bloqueado_hasta`), selector de tienda cuando el usuario tiene varias, tests. (Onil) |
| HU02 | Contrato `ObtenerMenuUseCase` y datos de menú por rol. | Servicio, adaptador JPA, `GET /api/auth/menu`, tests. (Onil) |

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
