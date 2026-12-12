import { DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';

import { AuthService } from '../../../core/auth/auth.service';
import { Dashboard, DashboardService, FiltrosDashboard, ItemCosto } from './dashboard.service';

/** Ancho (0–100) de la barra de un costo, relativo al mayor costo de su tabla. */
export function anchoBarra(costo: number, items: readonly ItemCosto[]): number {
  const maximo = Math.max(0, ...items.map((i) => i.costo));
  return maximo === 0 ? 0 : Math.round((costo / maximo) * 100);
}

/**
 * HU10 – Dashboard de mermas. JEFE ve su tienda; GERENTE puede filtrar por tienda.
 * Sin fechas, waste-service devuelve el mes en curso. La regla de qué tienda corresponde a cada rol
 * la aplica el backend: aquí el campo de tienda solo se muestra al GERENTE.
 */
@Component({
  selector: 'app-dashboard-mermas',
  imports: [DecimalPipe],
  templateUrl: './dashboard-mermas.html',
  styleUrl: './dashboard-mermas.scss',
})
export class DashboardMermas {
  private readonly servicio = inject(DashboardService);
  private readonly auth = inject(AuthService);

  readonly esGerente = computed(() => this.auth.rol() === 'GERENTE');

  readonly desde = signal('');
  readonly hasta = signal('');
  readonly tienda = signal('');

  readonly dashboard = signal<Dashboard | null>(null);
  readonly cargando = signal(true);
  readonly error = signal<string | null>(null);

  readonly secciones = computed(() => {
    const d = this.dashboard();
    return d
      ? [
          { id: 'division', titulo: 'Costo por división', items: d.costoPorDivision },
          { id: 'motivo', titulo: 'Costo por motivo', items: d.costoPorMotivo },
        ]
      : [];
  });

  readonly anchoBarra = anchoBarra;

  constructor() {
    this.cargar({});
  }

  onDesde(e: Event): void {
    this.desde.set((e.target as HTMLInputElement).value);
  }

  onHasta(e: Event): void {
    this.hasta.set((e.target as HTMLInputElement).value);
  }

  onTienda(e: Event): void {
    this.tienda.set((e.target as HTMLInputElement).value);
  }

  aplicar(): void {
    const desde = this.desde();
    const hasta = this.hasta();
    if (desde && hasta && desde > hasta) {
      this.error.set('La fecha "desde" no puede ser posterior a "hasta".');
      return;
    }

    let tiendaId: number | undefined;
    if (this.esGerente() && this.tienda().trim() !== '') {
      const numero = Number(this.tienda());
      if (!Number.isInteger(numero) || numero <= 0) {
        this.error.set('La tienda debe ser un número entero positivo.');
        return;
      }
      tiendaId = numero;
    }

    this.cargar({ desde: desde || undefined, hasta: hasta || undefined, tiendaId });
  }

  private cargar(filtros: FiltrosDashboard): void {
    this.cargando.set(true);
    this.error.set(null);
    this.servicio.consultar(filtros).subscribe({
      next: (dashboard) => {
        this.dashboard.set(dashboard);
        this.cargando.set(false);
      },
      error: (e) => {
        this.dashboard.set(null);
        this.mostrarError(e);
        this.cargando.set(false);
      },
    });
  }

  private mostrarError(e: unknown): void {
    if (e instanceof HttpErrorResponse && e.error?.detail) {
      this.error.set(e.error.detail);
    } else {
      this.error.set('No se pudo cargar el dashboard. Intente nuevamente.');
    }
  }
}
