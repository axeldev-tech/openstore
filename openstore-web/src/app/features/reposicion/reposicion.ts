import { DatePipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule, Validators } from '@angular/forms';
import { Observable } from 'rxjs';

import { Producto } from '../../core/api/catalog.models';
import { CatalogService } from '../../core/api/catalog.service';
import { InventoryService } from '../../core/api/inventory.service';
import { ReplenishmentService, SolicitudReposicion } from '../../core/api/replenishment.service';
import { AuthService } from '../../core/auth/auth.service';

/** HU07: el máximo debe ser mayor o igual al mínimo y ninguno negativo (el backend valida lo mismo). */
export function validarLimites(minimo: number | null, maximo: number | null): string | null {
  if (minimo === null || maximo === null || Number.isNaN(minimo) || Number.isNaN(maximo)) {
    return 'Indique el stock mínimo y el máximo.';
  }
  if (minimo < 0 || maximo < 0) {
    return 'Los límites no pueden ser negativos.';
  }
  if (maximo < minimo) {
    return 'El stock máximo debe ser mayor o igual al mínimo.';
  }
  return null;
}

/**
 * Reposición (jefe de tienda).
 * HU07 define límites de stock; HU08 compara el stock actual (inventory-service) con el mínimo y genera
 * una solicitud SUGERIDA; HU09 aprueba (con cantidades) o anula las solicitudes.
 */
@Component({
  selector: 'app-reposicion',
  imports: [ReactiveFormsModule, DatePipe, DecimalPipe],
  templateUrl: './reposicion.html',
  styleUrl: './reposicion.scss',
})
export class Reposicion {
  private readonly auth = inject(AuthService);
  private readonly catalogo = inject(CatalogService);
  private readonly inventario = inject(InventoryService);
  private readonly reposicion = inject(ReplenishmentService);

  readonly codigoCtrl = new FormControl('', { nonNullable: true, validators: [Validators.required] });
  readonly minimoCtrl = new FormControl<number | null>(null);
  readonly maximoCtrl = new FormControl<number | null>(null);

  readonly producto = signal<Producto | null>(null);
  readonly stockActual = signal<number | null>(null);
  readonly solicitudes = signal<SolicitudReposicion[]>([]);
  readonly nombres = signal<ReadonlyMap<number, string>>(new Map());
  readonly cantidades = signal<Record<string, number>>({});
  readonly motivos = signal<Record<number, string>>({});
  readonly mensaje = signal<string | null>(null);
  readonly error = signal<string | null>(null);
  readonly procesando = signal(false);

  constructor() {
    this.cargarSolicitudes();
  }

  buscar(): void {
    const codigo = this.codigoCtrl.value.trim();
    if (!codigo) {
      return;
    }
    this.limpiarAvisos();
    this.catalogo.buscarProducto(codigo).subscribe({
      next: (p) => {
        this.producto.set(p);
        this.recordarNombre(p.id, `${p.descripcion} (${p.sku})`);
        this.cargarStock(p.id);
      },
      error: (e) => {
        this.producto.set(null);
        this.mostrarError(e);
      },
    });
  }

  guardarLimites(): void {
    const p = this.producto();
    if (!p) {
      return;
    }
    const minimo = this.minimoCtrl.value;
    const maximo = this.maximoCtrl.value;
    const invalido = validarLimites(minimo, maximo);
    if (invalido) {
      this.error.set(invalido);
      return;
    }
    this.ejecutar(this.reposicion.definirLimites(p.id, minimo!, maximo!),
      `Límites guardados para ${p.descripcion}: mínimo ${minimo}, máximo ${maximo}.`, false);
  }

  revisarStock(): void {
    const p = this.producto();
    const stock = this.stockActual();
    const tienda = this.auth.tiendaActiva();
    if (!p || stock === null || !tienda) {
      return;
    }
    this.ejecutar(this.reposicion.registrarAlerta(tienda.id, p.id, stock),
      `Stock de ${p.descripcion} bajo el mínimo: se generó la solicitud sugerida.`, true);
  }

  cantidad(solicitudId: number, productoId: number, sugerida: number): number {
    return this.cantidades()[`${solicitudId}-${productoId}`] ?? sugerida;
  }

  cambiarCantidad(solicitudId: number, productoId: number, valor: string): void {
    this.cantidades.update((c) => ({ ...c, [`${solicitudId}-${productoId}`]: Number(valor) }));
  }

  cambiarMotivo(solicitudId: number, valor: string): void {
    this.motivos.update((m) => ({ ...m, [solicitudId]: valor }));
  }

  aprobar(s: SolicitudReposicion): void {
    const cantidades: Record<number, number> = {};
    s.detalles.forEach((d) => (cantidades[d.productoId] = this.cantidad(s.id, d.productoId, d.cantidadSugerida)));
    this.ejecutar(this.reposicion.aprobar(s.id, cantidades), `Solicitud #${s.id} aprobada.`, true);
  }

  anular(s: SolicitudReposicion): void {
    const motivo = (this.motivos()[s.id] ?? '').trim();
    if (!motivo) {
      this.error.set('Indique el motivo para anular la solicitud.');
      return;
    }
    this.ejecutar(this.reposicion.anular(s.id, motivo), `Solicitud #${s.id} anulada.`, true);
  }

  nombreProducto(id: number): string {
    return this.nombres().get(id) ?? `Producto #${id}`;
  }

  private cargarStock(productoId: number): void {
    this.inventario.stock([productoId]).subscribe({
      next: (s) => this.stockActual.set(s.length ? s[0].cantidad : 0),
      error: () => this.stockActual.set(null),
    });
  }

  private cargarSolicitudes(): void {
    this.reposicion.solicitudes().subscribe({
      next: (lista) => this.solicitudes.set(lista),
      error: (e) => this.mostrarError(e),
    });
  }

  private ejecutar(operacion: Observable<void>, exito: string, recargar: boolean): void {
    this.limpiarAvisos();
    this.procesando.set(true);
    operacion.subscribe({
      next: () => {
        this.procesando.set(false);
        this.mensaje.set(exito);
        if (recargar) {
          this.cargarSolicitudes();
        }
      },
      error: (e) => {
        this.procesando.set(false);
        this.mostrarError(e);
      },
    });
  }

  private recordarNombre(id: number, nombre: string): void {
    this.nombres.update((m) => new Map(m).set(id, nombre));
  }

  private limpiarAvisos(): void {
    this.mensaje.set(null);
    this.error.set(null);
  }

  private mostrarError(e: unknown): void {
    if (e instanceof HttpErrorResponse && e.error?.detail) {
      this.error.set(e.error.detail);
    } else if (e instanceof HttpErrorResponse && e.status === 404) {
      this.error.set('No se encontró el producto o la solicitud.');
    } else {
      this.error.set('No se pudo completar la operación. Intente nuevamente.');
    }
  }
}
