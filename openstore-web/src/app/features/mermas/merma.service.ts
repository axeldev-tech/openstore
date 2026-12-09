import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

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
  estado: string;
  costoTotal: number;
  totalLineas: number;
}

/** Cliente de waste-service. HU04, HU05 y HU11 agregan aquí sus llamadas. */
@Injectable({ providedIn: 'root' })
export class MermaService {
  private readonly http = inject(HttpClient);

  registrar(divisionId: number, lineas: LineaMermaRequest[]): Observable<MermaRegistrada> {
    return this.http.post<MermaRegistrada>('/api/waste/mermas', { divisionId, lineas });
  }
}
