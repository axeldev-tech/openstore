import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface EventoHistorial {
  estadoAnterior: string | null;
  estadoNuevo: string;
  usuarioId: number;
  comentario: string | null;
  fecha: string;
}

/** Cliente de HU11 (GET /api/waste/mermas/{id}/historial). Archivo aparte para no chocar con MermaService de HU04/HU05. */
@Injectable({ providedIn: 'root' })
export class HistorialService {
  private readonly http = inject(HttpClient);

  consultar(mermaId: number): Observable<EventoHistorial[]> {
    return this.http.get<EventoHistorial[]>(`/api/waste/mermas/${mermaId}/historial`);
  }
}
