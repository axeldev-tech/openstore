#!/bin/bash
# Despliega (o actualiza) OpenStore en la VM.
# Uso, desde la raíz del repositorio clonado:  ./openstore-infra/scripts/deploy.sh
# 1) crea .env con contraseñas aleatorias la primera vez, 2) agrega swap si no hay,
# 3) trae los últimos cambios de git, 4) compila las imágenes de una en una, 5) levanta todo y verifica.
set -euo pipefail
cd "$(dirname "$0")/.."
COMPOSE="docker compose -f docker-compose.prod.yml"

if [ ! -f .env ]; then
  cat > .env <<ENV
POSTGRES_ADMIN_USER=postgres
POSTGRES_ADMIN_PASSWORD=$(openssl rand -hex 24)
DB_PASSWORD=$(openssl rand -hex 24)
JWT_SECRET=$(openssl rand -hex 32)
ENV
  chmod 600 .env
  echo ">> .env creado con contraseñas aleatorias (no se sube a git)"
fi

# 6 JVM y PostgreSQL en 4 GB de RAM: el swap evita que el sistema mate procesos en un pico de memoria
if ! swapon --show | grep -q .; then
  echo ">> Creando 2 GB de swap"
  sudo fallocate -l 2G /swapfile
  sudo chmod 600 /swapfile
  sudo mkswap /swapfile >/dev/null
  sudo swapon /swapfile
  echo '/swapfile none swap sw 0 0' | sudo tee -a /etc/fstab >/dev/null
fi

echo ">> Actualizando el código"
git -C .. pull --ff-only || echo "   (sin cambios remotos o con cambios locales: se usa el código actual)"

# De una en una: compilar los 6 servicios a la vez agota la memoria de la VM
for servicio in auth catalog waste inventory replenishment indicators; do
  echo ">> Compilando ${servicio}-service"
  $COMPOSE build "${servicio}-service"
done

echo ">> Levantando"
$COMPOSE up -d --remove-orphans

echo ">> Esperando a que la API responda (puede tardar 1-2 minutos la primera vez)"
for _ in $(seq 1 60); do
  if curl -fs http://localhost/salud >/dev/null; then break; fi
  sleep 5
done
$COMPOSE ps
echo
echo "Salud:  $(curl -s http://localhost/salud)"
echo "Login:  $(curl -s -o /dev/null -w '%{http_code}' -X POST http://localhost/api/auth/login \
  -H 'Content-Type: application/json' -d '{"username":"operador1","password":"OpenStore123!"}') (200 = correcto)"
