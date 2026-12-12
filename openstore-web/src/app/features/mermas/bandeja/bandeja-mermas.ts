import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Observable } from 'rxjs';

import { CatalogService } from '../../../core/api/catalog.service';
import { InventoryService } from '../../../core/api/inventory.service';
import { Rol } from '../../../core/auth/auth.models';
import { AuthService } from '../../../core/auth/auth.service';
import { EstadoMerma, MermaDetalle, MermaResumen, MermaService } from '../merma.service';

export interface Acciones {
  validar: boolean;
  aprobar: boolean;
  rechazar: boolean;
}

const NINGUNA: Acciones = { validar: false, aprobar: false, rechazar: false };

/** Qué puede hacer cada rol según el estado (HU04 CA1-CA2, HU05 CA1). El backend valida lo mismo. */
export function accionesPermitidas(rol: Rol | null, estado: EstadoMerma): Acciones {
  if (rol === 'SUPERVISOR' && estado === 'REGISTRADA') {
    return { validar: true, aprobar: false, rechazar: true };
  }
  if (rol === 'JEFE' && estado === 'VALIDADA') {
    return { validar: false, aprobar: true, rechazar: true };
  }
  return NINGUNA;
}

/** Al abrir la bandeja, cada rol ve primero lo que tiene pendiente. */
export function estadoPendiente(rol: Rol | null): EstadoMerma | null {
  return rol === 'SUPERVISOR' ? 'REGISTRADA' : rol === 'JEFE' ? 'VALIDADA' : null;
}

export type Filtro = EstadoMerma | 'TODAS';

/**
 * HU04 (validar) y HU05 (aprobar) – Bandeja de mermas.
 * El supervisor valida o rechaza las mermas REGISTRADAS; el jefe de tienda aprueba o rechaza las VALIDADAS.
 * Al aprobar, waste-service descuenta el stock en inventory-service: el detalle muestra el stock actual
 * de cada producto para ver el efecto.
 */
@Component({
  selector: 'app-bandeja-mermas',
  imports: [ReactiveFormsModule, RouterLink, CurrencyPipe, DatePipe, DecimalPipe],
  templateUrl: './bandeja-mermas.html',
  styleUrl: './bandeja-mermas.scss',
})
export class BandejaMermas {
  private readonly auth = inject(AuthService);
  private readonly mermas = inject(MermaService);
  private readonly catalogo = inject(CatalogService);
  private readonly inventario = inject(InventoryService);

  readonly filtros: readonly { valor: Filtro; etiqueta: string }[] = [
    { valor: 'REGISTRADA', etiqueta: 'Registradas' },
    { valor: 'VALIDADA', etiqueta: 'Validadas' },
    { valor: 'APROBADA', etiqueta: 'Aprobadas' },
    { valor: 'RECHAZADA', etiqueta: 'Rechazadas' },
    { valor: 'TODAS', etiqueta: 'Todas' },
  ];

  readonly filtro = signal<Filtro>(estadoPendiente(this.auth.rol()) ?? 'TODAS');
  readonly lista = signal<MermaResumen[]>([]);
  readonly cargando = signal(false);
  readonly seleccionada = signal<MermaDetalle | null>(null);
  readonly stock = signal<ReadonlyMap<number, number>>(new Map());
  readonly divisiones = signal<ReadonlyMap<number, string>>(new Map());
  readonly motivos = signal<ReadonlyMap<number, string>>(new Map());
  readonly mensaje = signal<string | null>(null);
  readonly error = signal<string | null>(null);
  readonly procesando = signal(false);
  readonly acciones = computed(() => {
    const merma = this.seleccionada();
    return merma ? accionesPermitidas(this.auth.rol(), merma.estado) : NINGUNA;
  });

  readonly comentarioCtrl = new FormControl('', { nonNullable: true, validators: [Validators.maxLength(250)] });
  readonly motivoCtrl = new FormControl('', { nonNullable: true, validators: [Validators.maxLength(250)] });

  constructor() {
    this.catalogo.divisiones().subscribe({
      next: (ds) => this.divisiones.set(new Map(ds.map((d) => [d.id, d.nombre]))),
      error: (e) => this.mostrarError(e),
    });
    this.cargarLista();
  }

  cambiarFiltro(filtro: Filtro): void {
    this.filtro.set(filtro);
    this.seleccionada.set(null);
    this.mensaje.set(null);
    this.cargarLista();
  }

  seleccionar(id: number): void {
    this.mensaje.set(null);
    this.error.set(null);
    this.comentarioCtrl.reset();
    this.motivoCtrl.reset();
    this.cargarDetalle(id);
  }

  validar(): void {
    const merma = this.seleccionada();
    if (merma) {
      this.ejecutar(merma, this.mermas.validar(merma.id, this.comentarioCtrl.value.trim()), 'validada');
    }
  }

  aprobar(): void {
    const merma = this.seleccionada();
    if (merma) {
      this.ejecutar(merma, this.mermas.aprobar(merma.id), 'aprobada. El stock se descontó en inventario');
    }
  }

  rechazar(): void {
    const merma = this.seleccionada();
    const motivo = this.motivoCtrl.value.trim();
    if (!merma) {
      return;
    }
    if (!motivo) {
      this.error.set('Indique el motivo del rechazo.');
      return;
    }
    this.ejecutar(merma, this.mermas.rechazar(merma.id, motivo), 'rechazada');
  }

  nombreDivision(id: number): string {
    return this.divisiones().get(id) ?? `División ${id}`;
  }

  nombreMotivo(id: number): string {
    return this.motivos().get(id) ?? `Motivo ${id}`;
  }

  private cargarLista(): void {
    const filtro = this.filtro();
    this.cargando.set(true);
    this.mermas.listar(filtro === 'TODAS' ? undefined : filtro).subscribe({
      next: (lista) => {
        this.lista.set(lista);
        this.cargando.set(false);
      },
      error: (e) => {
        this.mostrarError(e);
        this.cargando.set(false);
      },
    });
  }

  private cargarDetalle(id: number): void {
    this.mermas.detalle(id).subscribe({
      next: (detalle) => {
        this.seleccionada.set(detalle);
        this.cargarStock(detalle);
        this.catalogo.motivos(detalle.divisionId).subscribe({
          next: (ms) => this.motivos.set(new Map(ms.map((m) => [m.id, m.descripcion]))),
          error: () => this.motivos.set(new Map()),
        });
      },
      error: (e) => this.mostrarError(e),
    });
  }

  private cargarStock(detalle: MermaDetalle): void {
    const ids = [...new Set(detalle.lineas.map((l) => l.productoId))];
    this.inventario.stock(ids).subscribe({
      next: (stock) => this.stock.set(new Map(stock.map((s) => [s.productoId, s.cantidad]))),
      // El stock es informativo: si inventory no responde, la bandeja sigue funcionando
      error: () => this.stock.set(new Map()),
    });
  }

  private ejecutar(merma: MermaDetalle, operacion: Observable<void>, resultado: string): void {
    this.procesando.set(true);
    this.error.set(null);
    this.mensaje.set(null);
    operacion.subscribe({
      next: () => {
        this.procesando.set(false);
        this.mensaje.set(`Merma ${merma.codigo} ${resultado}.`);
        this.comentarioCtrl.reset();
        this.motivoCtrl.reset();
        this.cargarLista();
        this.cargarDetalle(merma.id);
      },
      error: (e) => {
        this.procesando.set(false);
        this.mostrarError(e);
      },
    });
  }

  private mostrarError(e: unknown): void {
    if (e instanceof HttpErrorResponse && e.error?.detail) {
      this.error.set(e.error.detail);
    } else if (e instanceof HttpErrorResponse && e.status === 400) {
      this.error.set('Revise los datos ingresados.');
    } else {
      this.error.set('No se pudo completar la operación. Intente nuevamente.');
    }
  }
}
