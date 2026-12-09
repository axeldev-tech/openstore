import { CurrencyPipe, DecimalPipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { Division, MotivoMerma, Producto } from '../../../core/api/catalog.models';
import { CatalogService } from '../../../core/api/catalog.service';
import { MermaRegistrada, MermaService } from '../merma.service';

export interface LineaEnMemoria {
  producto: Producto;
  motivo: MotivoMerma;
  cantidad: number;
  lote?: string;
  codigoLeido: string;
}

/**
 * HU03 – Registrar merma (pantalla de referencia).
 * Flujo: elegir división → leer EAN con el lector USB (o escribir SKU) → motivo y cantidad → agregar a la lista
 * en memoria → registrar todas las líneas en una sola operación.
 */
@Component({
  selector: 'app-registro-merma',
  imports: [ReactiveFormsModule, CurrencyPipe, DecimalPipe],
  templateUrl: './registro-merma.html',
  styleUrl: './registro-merma.scss',
})
export class RegistroMerma {
  private readonly catalogo = inject(CatalogService);
  private readonly mermas = inject(MermaService);
  private readonly fb = inject(NonNullableFormBuilder);

  readonly divisiones = signal<Division[]>([]);
  readonly motivos = signal<MotivoMerma[]>([]);
  readonly lineas = signal<LineaEnMemoria[]>([]);
  readonly error = signal<string | null>(null);
  readonly registrada = signal<MermaRegistrada | null>(null);
  readonly enviando = signal(false);
  readonly costoTotal = computed(() =>
    this.lineas().reduce((total, l) => total + l.producto.costoUnitario * l.cantidad, 0),
  );

  readonly divisionCtrl = this.fb.control<number | null>(null, Validators.required);
  readonly lineaForm = this.fb.group({
    codigo: ['', Validators.required],
    motivoId: this.fb.control<number | null>(null, Validators.required),
    cantidad: this.fb.control<number | null>(null, [Validators.required, Validators.min(0.001)]),
    lote: [''],
  });

  constructor() {
    this.catalogo.divisiones().subscribe({
      next: (d) => this.divisiones.set(d),
      error: (e) => this.mostrarError(e),
    });
    this.divisionCtrl.valueChanges.subscribe((divisionId) => {
      this.motivos.set([]);
      this.lineas.set([]);
      if (divisionId) {
        this.catalogo.motivos(divisionId).subscribe({
          next: (m) => this.motivos.set(m),
          error: (e) => this.mostrarError(e),
        });
      }
    });
  }

  agregarLinea(): void {
    this.error.set(null);
    this.registrada.set(null);
    if (this.lineaForm.invalid || !this.divisionCtrl.value) {
      this.lineaForm.markAllAsTouched();
      return;
    }
    const { codigo, motivoId, cantidad, lote } = this.lineaForm.getRawValue();
    const motivo = this.motivos().find((m) => m.id === Number(motivoId));
    if (!motivo) {
      return;
    }
    this.catalogo.buscarProducto(codigo).subscribe({
      next: (producto) => {
        const problema = validarLinea(producto, motivo, Number(cantidad), lote);
        if (problema) {
          this.error.set(problema);
          return;
        }
        this.lineas.update((ls) => [
          ...ls,
          { producto, motivo, cantidad: Number(cantidad), lote: lote || undefined, codigoLeido: codigo.trim() },
        ]);
        this.lineaForm.reset({ codigo: '', motivoId, cantidad: null, lote: '' });
      },
      error: (e) => this.mostrarError(e),
    });
  }

  quitarLinea(indice: number): void {
    this.lineas.update((ls) => ls.filter((_, i) => i !== indice));
  }

  registrar(): void {
    const divisionId = this.divisionCtrl.value;
    if (!divisionId || this.lineas().length === 0) {
      return;
    }
    this.enviando.set(true);
    this.error.set(null);
    const lineas = this.lineas().map((l) => ({
      ...(/^\d{8,14}$/.test(l.codigoLeido) ? { ean: l.codigoLeido } : { sku: l.producto.sku }),
      motivoId: l.motivo.id,
      cantidad: l.cantidad,
      lote: l.lote,
    }));
    this.mermas.registrar(divisionId, lineas).subscribe({
      next: (r) => {
        this.registrada.set(r);
        this.lineas.set([]);
        this.enviando.set(false);
      },
      error: (e) => {
        this.mostrarError(e);
        this.enviando.set(false);
      },
    });
  }

  private mostrarError(e: unknown): void {
    if (e instanceof HttpErrorResponse && e.error?.detail) {
      this.error.set(e.error.detail);
    } else {
      this.error.set('No se pudo completar la operación. Intente nuevamente.');
    }
  }
}

/** Reglas que también valida el backend (HU03 CA3); en el frontend se adelantan para dar feedback inmediato. */
export function validarLinea(producto: Producto, motivo: MotivoMerma, cantidad: number, lote?: string): string | null {
  if (!(cantidad > 0)) {
    return 'La cantidad debe ser mayor que cero.';
  }
  if (!producto.admiteDecimales && !Number.isInteger(cantidad)) {
    return `${producto.descripcion}: la unidad ${producto.unidadMedida} no admite decimales.`;
  }
  if (motivo.requiereLote && !lote?.trim()) {
    return `El motivo "${motivo.descripcion}" exige indicar el lote.`;
  }
  return null;
}
