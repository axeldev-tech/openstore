import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type EstadoSolicitud = 'SUGERIDA' | 'APROBADA' | 'ANULADA';

export interface DetalleSolicitud {
  productoId: number;
  cantidadSugerida: number;
  cantidadAprobada: number | null;
  cantidadRecibida: number | null;
}

export interface SolicitudReposicion {
  id: number;
  tiendaId: number;
  estado: EstadoSolicitud;
  origen: string;
  fechaCreacion: string;
  gestionadoPor: number | null;
  fechaGestion: string | null;
  motivoAnulacion: string | null;
  detalles: DetalleSolicitud[];
}

/** Cliente de replenishment-service (HU07, HU08, HU09). */
@Injectable({ providedIn: 'root' })
export class ReplenishmentService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/replenishment';

  /** HU07: define el mínimo y el máximo de un producto en la tienda activa. */
  definirLimites(productoId: number, minimo: number, maximo: number): Observable<void> {
    return this.http.put<void>(`${this.base}/limites`, { productoId, minimo, maximo });
  }

  /** HU08: si el stock está bajo el mínimo, se genera (o actualiza) una solicitud SUGERIDA. */
  registrarAlerta(tiendaId: number, productoId: number, stockActual: number): Observable<void> {
    return this.http.post<void>(`${this.base}/alertas-stock`, { tiendaId, productoId, stockActual });
  }

  /** HU09. */
  solicitudes(): Observable<SolicitudReposicion[]> {
    return this.http.get<SolicitudReposicion[]>(`${this.base}/solicitudes`);
  }

  aprobar(id: number, cantidadesPorProducto: Record<number, number>): Observable<void> {
    return this.http.patch<void>(`${this.base}/solicitudes/${id}`, { accion: 'APROBAR', cantidadesPorProducto });
  }

  anular(id: number, motivo: string): Observable<void> {
    return this.http.patch<void>(`${this.base}/solicitudes/${id}`, { accion: 'ANULAR', motivo });
  }
}
