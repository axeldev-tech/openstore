import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type EstadoMerma = 'REGISTRADA' | 'VALIDADA' | 'APROBADA' | 'RECHAZADA';

export interface LineaMermaRequest {
  ean?: string;
  sku?: string;
  motivoId: number;
  cantidad: number;
  lote?: string;
  observacion?: string;
}

export interface MermaRegistrada {
  id: number;
  codigo: string;
  estado: EstadoMerma;
  costoTotal: number;
  totalLineas: number;
}

/** Fila de la bandeja (GET /api/waste/mermas). */
export interface MermaResumen {
  id: number;
  codigo: string;
  divisionId: number;
  estado: EstadoMerma;
  costoTotal: number;
  totalLineas: number;
  registradoPor: number;
  fechaRegistro: string;
}

export interface LineaDetalle {
  productoId: number;
  sku: string;
  descripcion: string;
  motivoId: number;
  cantidad: number;
  unidadMedida: string;
  costoUnitario: number;
  costo: number;
  lote: string | null;
  observacion: string | null;
}

export interface MermaDetalle {
  id: number;
  codigo: string;
  divisionId: number;
  estado: EstadoMerma;
  costoTotal: number;
  registradoPor: number;
  fechaRegistro: string;
  lineas: LineaDetalle[];
}

/** Cliente de waste-service. HU11 agrega aquí el historial. */
@Injectable({ providedIn: 'root' })
export class MermaService {
  private readonly http = inject(HttpClient);
  private readonly base = '/api/waste/mermas';

  /** HU03. */
  registrar(divisionId: number, lineas: LineaMermaRequest[]): Observable<MermaRegistrada> {
    return this.http.post<MermaRegistrada>(this.base, { divisionId, lineas });
  }

  /** Bandeja. Sin estado devuelve todas las mermas de la tienda. */
  listar(estado?: EstadoMerma): Observable<MermaResumen[]> {
    const params = estado ? new HttpParams().set('estado', estado) : undefined;
    return this.http.get<MermaResumen[]>(this.base, { params });
  }

  detalle(id: number): Observable<MermaDetalle> {
    return this.http.get<MermaDetalle>(`${this.base}/${id}`);
  }

  /** HU04 (SUPERVISOR). */
  validar(id: number, comentario?: string): Observable<void> {
    return this.http.patch<void>(`${this.base}/${id}/validar`, { comentario: comentario || null });
  }

  /** HU05 (JEFE): aprueba y descuenta el stock en inventory-service. */
  aprobar(id: number): Observable<void> {
    return this.http.patch<void>(`${this.base}/${id}/aprobar`, null);
  }

  /** SUPERVISOR rechaza mermas REGISTRADAS; JEFE, mermas VALIDADAS. */
  rechazar(id: number, motivo: string): Observable<void> {
    return this.http.patch<void>(`${this.base}/${id}/rechazar`, { motivo });
  }
}
