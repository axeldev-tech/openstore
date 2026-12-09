export type Rol = 'OPERADOR' | 'SUPERVISOR' | 'JEFE' | 'GERENTE';

export interface TiendaDisponible {
  id: number;
  codigo: string;
  nombre: string;
  rol: Rol;
}

/** Respuesta de POST /api/auth/login (auth-service). */
export interface SesionIniciada {
  token: string;
  expiraEnSegundos: number;
  tiendaId: number;
  rol: Rol;
  tiendas: TiendaDisponible[];
}

export interface Sesion extends SesionIniciada {
  username: string;
  expiraEn: number;
}
