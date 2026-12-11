import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface ItemCosto {
  etiqueta: string;
  costo: number;
}

export interface Dashboard {
  costoTotal: number;
  cantidadMermas: number;
  porcentajeAprobadas: number;
  costoPorDivision: ItemCosto[];
  costoPorMotivo: ItemCosto[];
}

export interface FiltrosDashboard {
  desde?: string;
  hasta?: string;
  tiendaId?: number;
}

/** Cliente de HU10 (GET /api/indicators/mermas). Los filtros vacíos no se envían. */
@Injectable({ providedIn: 'root' })
export class DashboardService {
  private readonly http = inject(HttpClient);

  consultar(filtros: FiltrosDashboard = {}): Observable<Dashboard> {
    let params = new HttpParams();
    if (filtros.desde) {
      params = params.set('desde', filtros.desde);
    }
    if (filtros.hasta) {
      params = params.set('hasta', filtros.hasta);
    }
    if (filtros.tiendaId !== undefined) {
      params = params.set('tiendaId', filtros.tiendaId);
    }
    return this.http.get<Dashboard>('/api/indicators/mermas', { params });
  }
}
