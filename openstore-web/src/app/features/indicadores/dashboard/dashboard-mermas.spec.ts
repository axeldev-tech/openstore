import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { Rol } from '../../../core/auth/auth.models';
import { AuthService } from '../../../core/auth/auth.service';
import { anchoBarra, DashboardMermas } from './dashboard-mermas';
import { Dashboard } from './dashboard.service';

const URL = '/api/indicators/mermas';

const DATOS: Dashboard = {
  costoTotal: 30.5,
  cantidadMermas: 4,
  porcentajeAprobadas: 75,
  costoPorDivision: [
    { etiqueta: 'División 10', costo: 23.5 },
    { etiqueta: 'División 20', costo: 7 },
  ],
  costoPorMotivo: [
    { etiqueta: 'Vencido', costo: 20 },
    { etiqueta: 'Rotura', costo: 7 },
    { etiqueta: 'Empaque roto', costo: 3.5 },
  ],
};

function crear(rol: Rol | null = 'JEFE') {
  TestBed.configureTestingModule({
    imports: [DashboardMermas],
    providers: [provideHttpClient(), provideHttpClientTesting(), { provide: AuthService, useValue: { rol: () => rol } }],
  });
  return {
    fixture: TestBed.createComponent(DashboardMermas),
    http: TestBed.inject(HttpTestingController),
  };
}

function escribir(fixture: { nativeElement: HTMLElement }, testId: string, valor: string): void {
  const input = fixture.nativeElement.querySelector(`[data-testid="${testId}"]`) as HTMLInputElement;
  input.value = valor;
  input.dispatchEvent(new Event('change'));
}

function pulsarAplicar(fixture: { nativeElement: HTMLElement }): void {
  (fixture.nativeElement.querySelector('[data-testid="aplicar"]') as HTMLButtonElement).click();
}

function texto(fixture: { nativeElement: HTMLElement }, testId: string): string {
  return fixture.nativeElement.querySelector(`[data-testid="${testId}"]`)?.textContent ?? '';
}

describe('anchoBarra', () => {
  it('calcula el ancho relativo al mayor costo y evita dividir entre cero', () => {
    const items = [
      { etiqueta: 'A', costo: 20 },
      { etiqueta: 'B', costo: 5 },
    ];
    expect(anchoBarra(20, items)).toBe(100);
    expect(anchoBarra(5, items)).toBe(25);
    expect(anchoBarra(0, [{ etiqueta: 'A', costo: 0 }])).toBe(0);
    expect(anchoBarra(1, [])).toBe(0);
  });
});

describe('DashboardMermas (HU10)', () => {
  it('al abrir pide los indicadores sin filtros y muestra KPIs y tablas', () => {
    const { fixture, http } = crear();
    http.expectOne((r) => r.url === URL && r.params.keys().length === 0).flush(DATOS);
    fixture.detectChanges();

    expect(texto(fixture, 'kpi-costo')).toContain('30.50');
    expect(texto(fixture, 'kpi-cantidad')).toContain('4');
    expect(texto(fixture, 'kpi-aprobadas')).toContain('75');
    const filasDivision = fixture.nativeElement.querySelectorAll('[data-testid="tabla-division"] tbody tr');
    const filasMotivo = fixture.nativeElement.querySelectorAll('[data-testid="tabla-motivo"] tbody tr');
    expect(filasDivision.length).toBe(2);
    expect(filasDivision[0].textContent).toContain('División 10');
    expect(filasDivision[0].textContent).toContain('23.50');
    expect(filasMotivo.length).toBe(3);
    expect(filasMotivo[0].textContent).toContain('Vencido');
  });

  it('avisa cuando no hay mermas en el periodo', () => {
    const { fixture, http } = crear();
    http.expectOne(URL).flush({ ...DATOS, cantidadMermas: 0, costoTotal: 0, porcentajeAprobadas: 0, costoPorDivision: [], costoPorMotivo: [] });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('No hay mermas registradas');
    expect(fixture.nativeElement.querySelector('[data-testid="kpis"]')).toBeNull();
  });

  it('si hay mermas pero ninguna aprobada, muestra los KPIs y el aviso en las tablas', () => {
    const { fixture, http } = crear();
    http.expectOne(URL).flush({ ...DATOS, cantidadMermas: 2, costoTotal: 0, porcentajeAprobadas: 0, costoPorDivision: [], costoPorMotivo: [] });
    fixture.detectChanges();

    expect(texto(fixture, 'kpi-cantidad')).toContain('2');
    expect(fixture.nativeElement.textContent).toContain('Sin costos aprobados en el periodo');
    expect(fixture.nativeElement.querySelector('[data-testid="tabla-division"]')).toBeNull();
  });

  it('muestra el mensaje del backend cuando falla (por ejemplo, waste-service no disponible)', () => {
    const { fixture, http } = crear();
    http.expectOne(URL).flush({ detail: 'waste-service no respondió' }, { status: 503, statusText: 'Service Unavailable' });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('waste-service no respondió');
    expect(fixture.nativeElement.querySelector('[data-testid="kpis"]')).toBeNull();
  });

  it('muestra un mensaje genérico si el error no trae detalle', () => {
    const { fixture, http } = crear();
    http.expectOne(URL).error(new ProgressEvent('error'));
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('No se pudo cargar el dashboard');
  });

  it('al aplicar fechas vuelve a consultar enviando desde y hasta', () => {
    const { fixture, http } = crear();
    http.expectOne(URL).flush(DATOS);
    fixture.detectChanges();

    escribir(fixture, 'desde', '2026-12-01');
    escribir(fixture, 'hasta', '2026-12-11');
    pulsarAplicar(fixture);

    const req = http.expectOne((r) => r.url === URL && r.params.get('desde') === '2026-12-01' && r.params.get('hasta') === '2026-12-11');
    expect(req.request.params.has('tiendaId')).toBe(false);
    req.flush({ ...DATOS, cantidadMermas: 9 });
    fixture.detectChanges();

    expect(texto(fixture, 'kpi-cantidad')).toContain('9');
  });

  it('si "desde" es posterior a "hasta" muestra error y no consulta', () => {
    const { fixture, http } = crear();
    http.expectOne(URL).flush(DATOS);
    fixture.detectChanges();

    escribir(fixture, 'desde', '2026-12-11');
    escribir(fixture, 'hasta', '2026-12-01');
    pulsarAplicar(fixture);
    fixture.detectChanges();

    http.expectNone(URL);
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('no puede ser posterior');
  });

  it('el JEFE no ve el campo de tienda', () => {
    const { fixture, http } = crear('JEFE');
    http.expectOne(URL).flush(DATOS);
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[data-testid="tienda"]')).toBeNull();
  });

  it('el GERENTE puede filtrar por tienda y se envía tiendaId', () => {
    const { fixture, http } = crear('GERENTE');
    http.expectOne(URL).flush(DATOS);
    fixture.detectChanges();

    escribir(fixture, 'tienda', '2');
    pulsarAplicar(fixture);

    http.expectOne((r) => r.url === URL && r.params.get('tiendaId') === '2').flush(DATOS);
  });

  it('el GERENTE con la tienda vacía consulta todas las tiendas (sin tiendaId)', () => {
    const { fixture, http } = crear('GERENTE');
    http.expectOne(URL).flush(DATOS);
    fixture.detectChanges();

    pulsarAplicar(fixture);

    http.expectOne((r) => r.url === URL && !r.params.has('tiendaId')).flush(DATOS);
  });

  it('una tienda inválida muestra error y no consulta', () => {
    const { fixture, http } = crear('GERENTE');
    http.expectOne(URL).flush(DATOS);
    fixture.detectChanges();

    escribir(fixture, 'tienda', '-3');
    pulsarAplicar(fixture);
    fixture.detectChanges();

    http.expectNone(URL);
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('número entero positivo');
  });
});
