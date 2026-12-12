import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { EventoHistorial, HistorialService } from './historial.service';

const ETIQUETAS: Record<string, string> = {
  REGISTRADA: 'Registrada',
  VALIDADA: 'Validada',
  APROBADA: 'Aprobada',
  RECHAZADA: 'Rechazada',
};

/** Texto legible de un estado; si llega uno desconocido, se muestra tal cual. */
export function etiquetaEstado(estado: string): string {
  return ETIQUETAS[estado] ?? estado;
}

/**
 * HU11 – Historial de estados de una merma, mostrado como línea de tiempo.
 * Lee el id de la ruta (mermas/:id/historial) y pide los eventos a waste-service.
 */
@Component({
  selector: 'app-historial-merma',
  imports: [DatePipe],
  templateUrl: './historial-merma.html',
  styleUrl: './historial-merma.scss',
})
export class HistorialMerma {
  private readonly historial = inject(HistorialService);

  readonly mermaId = Number(inject(ActivatedRoute).snapshot.paramMap.get('id'));
  readonly eventos = signal<EventoHistorial[]>([]);
  readonly cargando = signal(true);
  readonly error = signal<string | null>(null);
  readonly etiqueta = etiquetaEstado;

  constructor() {
    if (!Number.isInteger(this.mermaId) || this.mermaId <= 0) {
      this.error.set('El identificador de la merma no es válido.');
      this.cargando.set(false);
      return;
    }
    this.historial.consultar(this.mermaId).subscribe({
      next: (eventos) => {
        this.eventos.set(eventos);
        this.cargando.set(false);
      },
      error: (e) => {
        this.mostrarError(e);
        this.cargando.set(false);
      },
    });
  }

  private mostrarError(e: unknown): void {
    if (e instanceof HttpErrorResponse && e.error?.detail) {
      this.error.set(e.error.detail);
    } else {
      this.error.set('No se pudo cargar el historial. Intente nuevamente.');
    }
  }
}
