# openstore-infra

Infraestructura local de OpenStore: PostgreSQL 17 con una base por servicio, Nginx como punto de entrada y Docker Compose para levantar todo.

## Estructura esperada

Todo vive en el mismo repositorio, con esta estructura:

```
openstore/
├── openstore-commons
├── openstore-infra            <- esta carpeta
├── openstore-auth-service
├── openstore-catalog-service
├── openstore-waste-service
├── openstore-inventory-service
├── openstore-replenishment-service
├── openstore-indicators-service
└── openstore-web
```

> Para publicar en la nube (AWS EC2 + Vercel), ver [DESPLIEGUE.md](DESPLIEGUE.md).

## Levantar el entorno

```bash
cp .env.example .env          # y cambiar los valores
./scripts/build-all.sh        # compila commons, servicios y frontend
docker compose up --build
```

- Frontend y API: http://localhost:8080
- PostgreSQL: localhost:5432 (bases auth_db, catalog_db, waste_db, inventory_db, replenishment_db)

## Puertos internos

| Servicio | Puerto | Ruta pública (Nginx) | Base de datos |
|---|---|---|---|
| auth-service | 8081 | /api/auth/** | auth_db |
| catalog-service | 8082 | /api/catalog/** | catalog_db |
| waste-service | 8083 | /api/waste/** | waste_db |
| inventory-service | 8084 | /api/inventory/** | inventory_db |
| replenishment-service | 8085 | /api/replenishment/** | replenishment_db |
| indicators-service | 8086 | /api/indicators/** | (sin base, consulta a waste) |

## Usuarios de prueba

Los carga Flyway en auth-service (contraseña `OpenStore123!`):

| Usuario | Rol | Tiendas |
|---|---|---|
| operador1 | OPERADOR | T001 |
| supervisor1 | SUPERVISOR | T001 |
| jefe1 | JEFE | T001, T002 |
| gerente1 | GERENTE | T001, T002 |
