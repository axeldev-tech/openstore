import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Sesion } from '../../core/auth/auth.models';
import { SolicitudReposicion } from '../../core/api/replenishment.service';
import { Reposicion, validarLimites } from './reposicion';

const SUGERIDA: SolicitudReposicion = {
  id: 7,
  tiendaId: 1,
  estado: 'SUGERIDA',
  origen: 'ALERTA_STOCK',
  fechaCreacion: '2026-12-12T03:30:00',
  gestionadoPor: null,
  fechaGestion: null,
  motivoAnulacion: null,
  detalles: [{ productoId: 4, cantidadSugerida: 23, cantidadAprobada: null, cantidadRecibida: null }],
};

describe('validarLimites (HU07)', () => {
  it('exige ambos valores, no negativos y máximo >= mínimo', () => {
    expect(validarLimites(null, 10)).toContain('Indique');
    expect(validarLimites(-1, 10)).toContain('negativos');
    expect(validarLimites(20, 10)).toContain('mayor o igual');
    expect(validarLimites(10, 10)).toBeNull();
  });
});

describe('Reposicion', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<Reposicion>;

  beforeEach(() => {
    const sesion: Sesion = {
      token: 'jwt',
      expiraEnSegundos: 3600,
      tiendaId: 1,
      rol: 'JEFE',
      tiendas: [{ id: 1, codigo: 'T001', nombre: 'Tienda Centro', rol: 'JEFE' }],
      username: 'jefe1',
      expiraEn: Date.now() + 3_600_000,
    };
    localStorage.clear();
    localStorage.setItem('openstore.sesion', JSON.stringify(sesion));
    TestBed.configureTestingModule({
      imports: [Reposicion],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(Reposicion);
  });

  afterEach(() => http.verify());

  function buscarYogur(cmp: Reposicion, stock: number): void {
    cmp.codigoCtrl.setValue('7750000000042');
    cmp.buscar();
    http.expectOne((r) => r.url === '/api/catalog/productos' && r.params.get('ean') === '7750000000042').flush({
      id: 4, sku: '300001', descripcion: 'Yogur fresa 1 L', unidadMedida: 'UND', admiteDecimales: false, costoUnitario: 6.9,
    });
    http.expectOne((r) => r.url === '/api/inventory/stock').flush([{ productoId: 4, cantidad: stock }]);
  }

  it('define límites, genera la sugerencia con el stock actual y la aprueba', () => {
    const cmp = fixture.componentInstance;
    http.expectOne('/api/replenishment/solicitudes').flush([]);

    buscarYogur(cmp, 97);
    expect(cmp.stockActual()).toBe(97);

    cmp.minimoCtrl.setValue(98);
    cmp.maximoCtrl.setValue(120);
    cmp.guardarLimites();
    const put = http.expectOne('/api/replenishment/limites');
    expect(put.request.method).toBe('PUT');
    expect(put.request.body).toEqual({ productoId: 4, minimo: 98, maximo: 120 });
    put.flush(null);
    expect(cmp.mensaje()).toContain('Límites guardados');

    cmp.revisarStock();
    const alerta = http.expectOne('/api/replenishment/alertas-stock');
    expect(alerta.request.body).toEqual({ tiendaId: 1, productoId: 4, stockActual: 97 });
    alerta.flush(null);
    http.expectOne('/api/replenishment/solicitudes').flush([SUGERIDA]);
    expect(cmp.solicitudes().length).toBe(1);

    fixture.detectChanges();
    const vista = fixture.nativeElement as HTMLElement;
    expect(vista.querySelector('[data-testid="solicitud"]')?.textContent).toContain('Yogur fresa 1 L');

    cmp.cambiarCantidad(7, 4, '20');
    cmp.aprobar(SUGERIDA);
    const patch = http.expectOne('/api/replenishment/solicitudes/7');
    expect(patch.request.body).toEqual({ accion: 'APROBAR', cantidadesPorProducto: { 4: 20 } });
    patch.flush(null);
    http.expectOne('/api/replenishment/solicitudes').flush([{ ...SUGERIDA, estado: 'APROBADA' }]);
    expect(cmp.mensaje()).toContain('aprobada');
  });

  it('muestra el motivo del backend cuando el stock no está bajo el mínimo', () => {
    const cmp = fixture.componentInstance;
    http.expectOne('/api/replenishment/solicitudes').flush([]);
    buscarYogur(cmp, 100);

    cmp.revisarStock();
    http.expectOne('/api/replenishment/alertas-stock').flush(
      { detail: 'El stock no está por debajo del mínimo' },
      { status: 422, statusText: 'Unprocessable' },
    );

    expect(cmp.error()).toBe('El stock no está por debajo del mínimo');
  });

  it('valida los límites y el motivo de anulación antes de llamar al backend', () => {
    const cmp = fixture.componentInstance;
    http.expectOne('/api/replenishment/solicitudes').flush([SUGERIDA]);
    buscarYogur(cmp, 50);

    cmp.minimoCtrl.setValue(30);
    cmp.maximoCtrl.setValue(10);
    cmp.guardarLimites();
    expect(cmp.error()).toContain('mayor o igual');

    cmp.anular(SUGERIDA);
    expect(cmp.error()).toContain('motivo');

    cmp.cambiarMotivo(7, 'Stock llegó por otra vía');
    cmp.anular(SUGERIDA);
    const patch = http.expectOne('/api/replenishment/solicitudes/7');
    expect(patch.request.body).toEqual({ accion: 'ANULAR', motivo: 'Stock llegó por otra vía' });
    patch.flush(null);
    http.expectOne('/api/replenishment/solicitudes').flush([]);
    expect(cmp.nombreProducto(99)).toBe('Producto #99');
  });

  it('producto inexistente muestra error', () => {
    const cmp = fixture.componentInstance;
    http.expectOne('/api/replenishment/solicitudes').flush([]);
    cmp.codigoCtrl.setValue('999999');
    cmp.buscar();
    http.expectOne((r) => r.url === '/api/catalog/productos').flush({}, { status: 404, statusText: 'Not Found' });
    expect(cmp.producto()).toBeNull();
    expect(cmp.error()).toContain('No se encontró');
  });
});
