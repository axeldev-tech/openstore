# Despliegue: backend en AWS EC2, frontend en Vercel

```
Navegador ──HTTPS──► Vercel (Angular)
                        │  /api/*  (rewrite en vercel.json)
                        ▼
                  EC2 :80  Nginx (gateway)
                        ├── auth-service        :8081
                        ├── catalog-service     :8082
                        ├── waste-service       :8083 ──► catalog, inventory
                        ├── inventory-service   :8084
                        ├── replenishment-svc   :8085
                        ├── indicators-service  :8086
                        └── PostgreSQL 17 (no expuesto a internet)
```

El navegador solo habla con Vercel (HTTPS incluido). Vercel reenvía `/api/*` a la EC2, así que no hay CORS ni certificados que configurar en la VM.

## 1. Crear la instancia EC2

1. Cuenta nueva de AWS con el plan gratuito (créditos para 6 meses). Si ya tuviste una cuenta, no aplica el crédito.
2. **EC2 → Launch instance**:
   - Nombre: `openstore`
   - AMI: **Ubuntu Server 24.04 LTS** (x86_64)
   - Tipo: **c7i-flex.large** (2 vCPU, 4 GB). Las micro/small no alcanzan para 6 servicios Spring Boot.
   - Key pair: crear una nueva (`openstore.pem`) y guardarla.
   - Almacenamiento: 20 GB gp3.
   - Security group, reglas de entrada:
     - SSH (22) solo desde **My IP**
     - HTTP (80) desde `0.0.0.0/0`
3. **EC2 → Elastic IPs → Allocate** y luego **Associate** con la instancia. Así la IP no cambia si la reinicias.

## 2. Preparar la VM e instalar Docker

```bash
ssh -i openstore.pem ubuntu@IP_ELASTICA_EC2
git clone https://github.com/axeldev-tech/openstore.git
bash openstore/openstore-infra/scripts/instalar-docker.sh
exit            # salir y volver a entrar para usar docker sin sudo
```

## 3. Levantar el backend

```bash
ssh -i openstore.pem ubuntu@IP_ELASTICA_EC2
cd openstore
git checkout main        # o la rama que quieras desplegar
bash openstore-infra/scripts/deploy.sh
```

La primera vez tarda unos 10-15 minutos (descarga dependencias y compila los 6 servicios). El script:

- crea `openstore-infra/.env` con contraseñas aleatorias (no se sube a git);
- agrega 2 GB de swap;
- compila las imágenes de una en una y levanta todo;
- al final muestra `Salud: {"status":"UP"}` y `Login: 200`.

Comprobación desde tu navegador: `http://IP_ELASTICA_EC2/salud`.

## 4. Publicar el frontend en Vercel

1. En `openstore-web/vercel.json` reemplaza `IP_ELASTICA_EC2` por la IP elástica real, haz commit y push.
2. En [vercel.com](https://vercel.com) entra con tu cuenta de GitHub → **Add New → Project** → importa el repo `openstore`.
3. **Root Directory: `openstore-web`**. El resto lo toma de `vercel.json` (build `npm run build`, salida `dist/openstore-web/browser`).
4. **Deploy**. Vercel te da una URL tipo `https://openstore-xxxx.vercel.app`.

Cada push a la rama de producción de Vercel vuelve a publicar el frontend solo.

## 5. Guion de la demo (dos funcionalidades)

Usuarios: `operador1`, `supervisor1`, `jefe1` · contraseña `OpenStore123!` · tienda T001.

1. **operador1 → Registrar merma (HU03):** división Lácteos, EAN `7750000000042`, motivo Empaque roto, cantidad 3 → Registrar.
2. **supervisor1 → Bandeja (HU04):** aparece en Registradas → seleccionar → el stock del yogur muestra 100 → **Validar**.
3. **jefe1 → Bandeja (HU05):** aparece en Validadas → **Aprobar y descontar stock** → el stock baja a **97**: waste-service llamó a inventory-service.
4. Opcional: aprobar otra vez desde dos pestañas a la vez para mostrar el 409 (control de concurrencia).

## Operación

```bash
cd ~/openstore/openstore-infra
docker compose -f docker-compose.prod.yml ps                      # estado
docker compose -f docker-compose.prod.yml logs -f waste-service   # logs de un servicio
docker compose -f docker-compose.prod.yml restart waste-service   # reiniciar uno
bash scripts/deploy.sh                                            # actualizar tras un push
docker compose -f docker-compose.prod.yml down                    # apagar (los datos quedan en el volumen)
```

**Costos:** detén la instancia cuando no la uses (EC2 → Instance state → Stop) para ahorrar crédito. Con la IP elástica asociada, la IP se mantiene al volver a encenderla; luego ejecuta `bash scripts/deploy.sh` o `docker compose -f docker-compose.prod.yml up -d`.

## Problemas frecuentes

| Síntoma | Causa probable | Qué hacer |
|---|---|---|
| `/salud` no responde | El puerto 80 no está abierto | Revisar la regla HTTP del security group |
| Un servicio se reinicia en bucle | Falta memoria | `docker stats`; confirmar que existe el swap (`swapon --show`) |
| La web dice "No se pudo completar la operación" al iniciar sesión | `vercel.json` apunta a otra IP o la EC2 está detenida | Corregir la IP en `vercel.json` y hacer push, o encender la instancia |
| Error 503 al aprobar | inventory-service caído | `logs inventory-service`; la merma sigue VALIDADA, se puede reintentar |
