#!/bin/bash
# Compila todo desde la raíz del monorepo: commons -> servicios (pom agregador) -> frontend.
# Requisitos: Java 21, Maven 3.9+, Node 22+. En Windows, ejecutar desde Git Bash.
set -euo pipefail
cd "$(dirname "$0")/../.."

echo ">> Backend (commons + 6 servicios)"
mvn -q package -DskipTests

echo ">> openstore-web"
(cd openstore-web && npm ci && npm run build)

echo "Listo. Ahora: cd openstore-infra && docker compose up --build"
