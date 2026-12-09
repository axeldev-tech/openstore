import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { Division, MotivoMerma, Producto } from './catalog.models';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly http = inject(HttpClient);

  divisiones(): Observable<Division[]> {
    return this.http.get<Division[]>('/api/catalog/divisiones');
  }

  motivos(divisionId: number): Observable<MotivoMerma[]> {
    return this.http.get<MotivoMerma[]>(`/api/catalog/divisiones/${divisionId}/motivos`);
  }

  /** Código de barras leído con el lector USB (EAN) o SKU escrito a mano. */
  buscarProducto(codigo: string): Observable<Producto> {
    const limpio = codigo.trim();
    const params = /^\d{8,14}$/.test(limpio) ? new HttpParams().set('ean', limpio) : new HttpParams().set('sku', limpio);
    return this.http.get<Producto>('/api/catalog/productos', { params });
  }
}
