import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { StockActual } from './inventory.models';

/** Cliente de inventory-service. HU06 agrega aquí los ajustes por conteo. */
@Injectable({ providedIn: 'root' })
export class InventoryService {
  private readonly http = inject(HttpClient);

  /** Stock actual de la tienda activa para los productos indicados. */
  stock(productoIds: number[]): Observable<StockActual[]> {
    const params = new HttpParams().set('productoIds', productoIds.join(','));
    return this.http.get<StockActual[]>('/api/inventory/stock', { params });
  }
}
