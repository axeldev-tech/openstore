#!/bin/bash
# Crea una base de datos y un usuario por servicio (patrón base de datos por servicio).
# indicators-service no tiene base de datos: consulta a waste-service.
set -euo pipefail

for svc in auth catalog waste inventory replenishment; do
  psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" <<-SQL
    CREATE USER ${svc}_user WITH PASSWORD '${DB_PASSWORD}';
    CREATE DATABASE ${svc}_db OWNER ${svc}_user;
SQL
done
