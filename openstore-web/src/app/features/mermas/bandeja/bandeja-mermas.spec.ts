import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';

import { Rol, Sesion } from '../../../core/auth/auth.models';
import { MermaDetalle } from '../merma.service';
import { BandejaMermas, accionesPermitidas, estadoPendiente } from './bandeja-mermas';

function iniciarSesionComo(rol: Rol): void {
  const sesion: Sesion = {
    token: 'jwt',
    expiraEnSegundos: 3600,
    tiendaId: 1,
    rol,
    tiendas: [{ id: 1, codigo: 'T001', nombre: 'Tienda Centro', rol }],
    username: rol.toLowerCase() + '1',
    expiraEn: Date.now() + 3_600_000,
  };
  localStorage.setItem('openstore.sesion', JSON.stringify(sesion));
}

const DETALLE: MermaDetalle = {
  id: 20,
  codigo: 'MER-2026-000020',
  divisionId: 3,
  estado: 'REGISTRADA',
  costoTotal: 20.7,
  registradoPor: 1,
  fechaRegistro: '2026-12-11T09:00:00',
  lineas: [
    {
      productoId: 4,
      sku: '300001',
      descripcion: 'Yogur fresa 1 L',
      motivoId: 3,
      cantidad: 3,
      unidadMedida: 'UND',
      costoUnitario: 6.9,
      costo: 20.7,
      lote: null,
      observacion: null,
    },
  ],
};

describe('accionesPermitidas (HU04 CA1, HU05 CA1)', () => {
  it('el supervisor valida o rechaza solo mermas registradas', () => {
    expect(accionesPermitidas('SUPERVISOR', 'REGISTRADA')).toEqual({ validar: true, aprobar: false, rechazar: true });
    expect(accionesPermitidas('SUPERVISOR', 'VALIDADA')).toEqual({ validar: false, aprobar: false, rechazar: false });
  });

  it('el jefe aprueba o rechaza solo mermas validadas', () => {
    expect(accionesPermitidas('JEFE', 'VALIDADA')).toEqual({ validar: false, aprobar: true, rechazar: true });
    expect(accionesPermitidas('JEFE', 'REGISTRADA').aprobar).toBe(false);
  });

  it('nadie actúa sobre mermas cerradas', () => {
    expect(accionesPermitidas('JEFE', 'APROBADA')).toEqual({ validar: false, aprobar: false, rechazar: false });
    expect(accionesPermitidas('OPERADOR', 'REGISTRADA').validar).toBe(false);
  });

  it('cada rol abre la bandeja en lo que tiene pendiente', () => {
    expect(estadoPendiente('SUPERVISOR')).toBe('REGISTRADA');
    expect(estadoPendiente('JEFE')).toBe('VALIDADA');
    expect(estadoPendiente('GERENTE')).toBeNull();
  });
});

describe('BandejaMermas', () => {
  let http: HttpTestingController;
  let fixture: ComponentFixture<BandejaMermas>;

  function render(): HTMLElement {
    fixture.detectChanges();
    return fixture.nativeElement as HTMLElement;
  }

  function crear(rol: Rol) {
    localStorage.clear();
    iniciarSesionComo(rol);
    TestBed.configureTestingModule({
      imports: [BandejaMermas],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])],
    });
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(BandejaMermas);
    http.expectOne('/api/catalog/divisiones').flush([{ id: 3, codigo: 'LAC', nombre: 'Lácteos' }]);
    return fixture.componentInstance;
  }

  function abrirDetalle(cmp: BandejaMermas, detalle: MermaDetalle, stock: number): void {
    cmp.seleccionar(detalle.id);
    http.expectOne(`/api/waste/mermas/${detalle.id}`).flush(detalle);
    http.expectOne((r) => r.url === '/api/inventory/stock' && r.params.get('productoIds') === '4').flush([
      { productoId: 4, cantidad: stock },
    ]);
    http.expectOne('/api/catalog/divisiones/3/motivos').flush([
      { id: 3, codigo: 'EMPAQUE', descripcion: 'Empaque roto', requiereLote: false },
    ]);
  }

  afterEach(() => http.verify());

  it('el supervisor ve las registradas, valida y la bandeja se recarga', () => {
    const cmp = crear('SUPERVISOR');
    http.expectOne((r) => r.url === '/api/waste/mermas' && r.params.get('estado') === 'REGISTRADA').flush([
      { id: 20, codigo: 'MER-2026-000020', divisionId: 3, estado: 'REGISTRADA', costoTotal: 20.7, totalLineas: 1, registradoPor: 1, fechaRegistro: '2026-12-11T09:00:00' },
    ]);
    expect(cmp.lista().length).toBe(1);
    expect(cmp.nombreDivision(3)).toBe('Lácteos');

    abrirDetalle(cmp, DETALLE, 100);
    expect(cmp.acciones().validar).toBe(true);
    expect(cmp.stock().get(4)).toBe(100);
    expect(cmp.nombreMotivo(3)).toBe('Empaque roto');
    const vista = render();
    expect(vista.querySelectorAll('[data-testid="fila"]').length).toBe(1);
    expect(vista.querySelector('[data-testid="estado"]')?.textContent).toContain('REGISTRADA');
    expect(vista.querySelector('[data-testid="stock"]')?.textContent?.trim()).toBe('100');
    expect(vista.querySelector('[data-testid="validar"]')).not.toBeNull();
    expect(vista.querySelector('[data-testid="aprobar"]')).toBeNull();
    expect(vista.querySelector('[data-testid="ver-historial"]')?.getAttribute('href')).toBe('/mermas/20/historial');

    cmp.comentarioCtrl.setValue(' Conforme ');
    cmp.validar();
    const patch = http.expectOne('/api/waste/mermas/20/validar');
    expect(patch.request.method).toBe('PATCH');
    expect(patch.request.body).toEqual({ comentario: 'Conforme' });
    patch.flush(null);

    expect(cmp.mensaje()).toBe('Merma MER-2026-000020 validada.');
    http.expectOne((r) => r.url === '/api/waste/mermas' && r.params.get('estado') === 'REGISTRADA').flush([]);
    http.expectOne('/api/waste/mermas/20').flush({ ...DETALLE, estado: 'VALIDADA' });
    http.expectOne((r) => r.url === '/api/inventory/stock').flush([{ productoId: 4, cantidad: 100 }]);
    http.expectOne('/api/catalog/divisiones/3/motivos').flush([]);
    expect(cmp.seleccionada()?.estado).toBe('VALIDADA');
    expect(cmp.acciones().validar).toBe(false);
  });

  it('el jefe aprueba y el detalle muestra el stock descontado', () => {
    const cmp = crear('JEFE');
    http.expectOne((r) => r.url === '/api/waste/mermas' && r.params.get('estado') === 'VALIDADA').flush([]);
    abrirDetalle(cmp, { ...DETALLE, estado: 'VALIDADA' }, 100);
    expect(cmp.acciones().aprobar).toBe(true);

    cmp.aprobar();
    http.expectOne('/api/waste/mermas/20/aprobar').flush(null);

    expect(cmp.mensaje()).toContain('aprobada');
    http.expectOne((r) => r.url === '/api/waste/mermas').flush([]);
    http.expectOne('/api/waste/mermas/20').flush({ ...DETALLE, estado: 'APROBADA' });
    http.expectOne((r) => r.url === '/api/inventory/stock').flush([{ productoId: 4, cantidad: 97 }]);
    http.expectOne('/api/catalog/divisiones/3/motivos').flush([]);
    expect(cmp.stock().get(4)).toBe(97);
    const vista = render();
    expect(vista.querySelector('[data-testid="mensaje"]')?.textContent).toContain('aprobada');
    expect(vista.querySelector('[data-testid="stock"]')?.textContent?.trim()).toBe('97');
    expect(vista.querySelector('[data-testid="aprobar"]')).toBeNull();
  });

  it('rechazar sin motivo no llama al backend', () => {
    const cmp = crear('SUPERVISOR');
    http.expectOne((r) => r.url === '/api/waste/mermas').flush([]);
    abrirDetalle(cmp, DETALLE, 100);

    cmp.rechazar();

    expect(cmp.error()).toBe('Indique el motivo del rechazo.');
    expect(render().querySelector('[role="alert"]')?.textContent).toContain('motivo del rechazo');
  });

  it('muestra el detalle del error que devuelve el backend', () => {
    const cmp = crear('JEFE');
    http.expectOne((r) => r.url === '/api/waste/mermas').flush([]);
    abrirDetalle(cmp, { ...DETALLE, estado: 'VALIDADA' }, 100);

    cmp.motivoCtrl.setValue('No corresponde');
    cmp.rechazar();
    const patch = http.expectOne('/api/waste/mermas/20/rechazar');
    expect(patch.request.body).toEqual({ motivo: 'No corresponde' });
    patch.flush(
      { detail: 'La merma MER-2026-000020 está APROBADA y no puede pasar a RECHAZADA' },
      { status: 409, statusText: 'Conflict' },
    );

    expect(cmp.error()).toContain('no puede pasar a RECHAZADA');
    expect(cmp.procesando()).toBe(false);
  });

  it('cambiar de filtro vuelve a consultar la bandeja', () => {
    const cmp = crear('GERENTE');
    http.expectOne((r) => r.url === '/api/waste/mermas' && !r.params.has('estado')).flush([]);

    cmp.cambiarFiltro('APROBADA');

    http.expectOne((r) => r.url === '/api/waste/mermas' && r.params.get('estado') === 'APROBADA').flush([]);
    expect(cmp.filtro()).toBe('APROBADA');
    const vista = render();
    expect(vista.textContent).toContain('No hay mermas en este estado.');
    expect(vista.textContent).toContain('Seleccione una merma de la lista.');
  });
});
