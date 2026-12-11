# openstore-web

Frontend web de OpenStore en Angular 22 (componentes standalone, signals, nuevo control flow y pruebas con Vitest).

## Qué hay

| Parte | Estado |
|---|---|
| Login, sesión JWT, interceptor (Bearer + cierre de sesión en 401), guards por autenticación y por rol | Base técnica lista |
| Layout con menú filtrado por el rol de la tienda activa | Lista; TODO(HU02): leer el menú de `GET /api/auth/menu` |
| **Registrar merma (HU03)** | **Pantalla de referencia completa**: división → lectura de EAN con lector USB o SKU → motivo y cantidad → lista en memoria → registro único |
| **Bandeja de mermas (HU04/HU05)** | **Completa**: filtros por estado, detalle con stock actual (inventory-service), validar/rechazar (SUPERVISOR) y aprobar/rechazar (JEFE) |
| Historial (HU11), ajustes (HU06), reposición (HU07-HU09), dashboard (HU10) | Rutas creadas con pantalla pendiente; cada responsable reemplaza el `Placeholder` de su ruta en `app.routes.ts` |

## Estructura

```
src/app
├── core
│   ├── auth        # AuthService, interceptor, guards
│   ├── api         # clientes de servicios compartidos (catálogo)
│   └── menu        # opciones de menú por rol
├── layout/shell    # barra lateral + cabecera
└── features        # una carpeta por funcionalidad (login, mermas, ...)
```

Patrón a seguir (ver `features/mermas/registro`): componente con signals + servicio que llama a la API + reglas de validación en funciones puras con su test.

## Ejecutar

```bash
npm ci
npm start          # http://localhost:4200; cada /api/<servicio> va al puerto del servicio levantado desde IntelliJ (8081-8086)
npm test           # pruebas unitarias (Vitest)
npm run build      # genera dist/openstore-web/browser, que sirve Nginx
```

Usuarios de prueba: `operador1`, `supervisor1`, `jefe1`, `gerente1` con contraseña `OpenStore123!`.
