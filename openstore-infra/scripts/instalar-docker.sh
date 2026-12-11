#!/bin/bash
# Prepara una VM Ubuntu 24.04 (por ejemplo AWS EC2): instala git, Docker Engine y el plugin de Compose.
# Uso (una sola vez):  bash instalar-docker.sh
set -euo pipefail

sudo apt-get update -y
sudo apt-get install -y ca-certificates curl git openssl
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker "$USER"

echo
echo "Docker instalado: $(docker --version)"
echo "Cierra la sesión SSH y vuelve a entrar para usar docker sin sudo."
