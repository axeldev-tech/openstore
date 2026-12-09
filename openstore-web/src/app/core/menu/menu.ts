import { Rol } from '../auth/auth.models';

export interface OpcionMenu {
  codigo: string;
  nombre: string;
  ruta: string;
  roles: readonly Rol[];
}

/**
 * Menú por rol. Refleja los datos que carga Flyway en auth-service (V2__datos_iniciales.sql).
 * TODO(HU02, Onil): reemplazar esta lista fija por GET /api/auth/menu.
 */
export const MENU: readonly OpcionMenu[] = [
  { codigo: 'MERMA_REGISTRAR', nombre: 'Registrar merma', ruta: '/mermas/registro', roles: ['OPERADOR', 'SUPERVISOR', 'JEFE'] },
  { codigo: 'MERMA_BANDEJA', nombre: 'Bandeja de mermas', ruta: '/mermas/bandeja', roles: ['SUPERVISOR', 'JEFE'] },
  { codigo: 'AJUSTE_INVENTARIO', nombre: 'Ajuste de inventario', ruta: '/inventario/ajustes', roles: ['OPERADOR', 'SUPERVISOR'] },
  { codigo: 'REPOSICION', nombre: 'Reposición', ruta: '/reposicion', roles: ['JEFE'] },
  { codigo: 'DASHBOARD_MERMAS', nombre: 'Dashboard de mermas', ruta: '/indicadores/mermas', roles: ['JEFE', 'GERENTE'] },
];
