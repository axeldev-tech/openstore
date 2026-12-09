import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { MotivoMerma, Producto } from '../../../core/api/catalog.models';
import { RegistroMerma, validarLinea } from './registro-merma';

const YOGUR: Producto = { id: 4, sku: '300001', descripcion: 'Yogur fresa 1 L', unidadMedida: 'UND', admiteDecimales: false, costoUnitario: 6.9 };
const PLATANO: Producto = { id: 1, sku: '100001', descripcion: 'Plátano x kg', unidadMedida: 'KG', admiteDecimales: true, costoUnitario: 2.5 };
const EMPAQUE: MotivoMerma = { id: 3, codigo: 'EMPAQUE', descripcion: 'Empaque roto', requiereLote: false };
const VENCIDO: MotivoMerma = { id: 1, codigo: 'VENCIDO', descripcion: 'Producto vencido', requiereLote: true };

describe('validarLinea (HU03 CA3)', () => {
  it('rechaza cantidades decimales en unidades UND', () => {
    expect(validarLinea(YOGUR, EMPAQUE, 1.5)).toContain('no admite decimales');
  });

  it('acepta decimales en KG', () => {
    expect(validarLinea(PLATANO, EMPAQUE, 1.25)).toBeNull();
  });

  it('exige lote cuando el motivo lo requiere', () => {
    expect(validarLinea(YOGUR, VENCIDO, 2, ' ')).toContain('exige indicar el lote');
    expect(validarLinea(YOGUR, VENCIDO, 2, 'L-01')).toBeNull();
  });

  it('rechaza cantidad cero', () => {
    expect(validarLinea(PLATANO, EMPAQUE, 0)).toContain('mayor que cero');
  });
});

describe('RegistroMerma', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [RegistroMerma],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  it('arma la lista en memoria y registra todas las líneas en una sola llamada', () => {
    const fixture = TestBed.createComponent(RegistroMerma);
    const cmp = fixture.componentInstance;
    http.expectOne('/api/catalog/divisiones').flush([{ id: 3, codigo: 'LAC', nombre: 'Lácteos' }]);

    cmp.divisionCtrl.setValue(3);
    http.expectOne('/api/catalog/divisiones/3/motivos').flush([EMPAQUE]);

    cmp.lineaForm.setValue({ codigo: '7750000000042', motivoId: 3, cantidad: 2, lote: '' });
    cmp.agregarLinea();
    http.expectOne((r) => r.url === '/api/catalog/productos' && r.params.get('ean') === '7750000000042').flush(YOGUR);

    expect(cmp.lineas().length).toBe(1);
    expect(cmp.costoTotal()).toBeCloseTo(13.8);

    cmp.registrar();
    const post = http.expectOne('/api/waste/mermas');
    expect(post.request.body).toEqual({
      divisionId: 3,
      lineas: [{ ean: '7750000000042', motivoId: 3, cantidad: 2, lote: undefined }],
    });
    post.flush({ id: 10, codigo: 'MER-2026-000001', estado: 'REGISTRADA', costoTotal: 13.8, totalLineas: 1 });

    expect(cmp.registrada()?.codigo).toBe('MER-2026-000001');
    expect(cmp.lineas().length).toBe(0);
  });
});
