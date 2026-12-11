import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';

import { etiquetaEstado, HistorialMerma } from './historial-merma';

function crear(id: string) {
  TestBed.configureTestingModule({
    imports: [HistorialMerma],
    providers: [
      provideHttpClient(),
      provideHttpClientTesting(),
      { provide: ActivatedRoute, useValue: { snapshot: { paramMap: convertToParamMap({ id }) } } },
    ],
  });
  return {
    fixture: TestBed.createComponent(HistorialMerma),
    http: TestBed.inject(HttpTestingController),
  };
}

describe('etiquetaEstado', () => {
  it('traduce los estados conocidos y deja pasar los desconocidos', () => {
    expect(etiquetaEstado('APROBADA')).toBe('Aprobada');
    expect(etiquetaEstado('OTRO')).toBe('OTRO');
  });
});

describe('HistorialMerma (HU11)', () => {
  it('pide el historial de la merma de la ruta y lo muestra como línea de tiempo', () => {
    const { fixture, http } = crear('10');
    http.expectOne('/api/waste/mermas/10/historial').flush([
      { estadoAnterior: null, estadoNuevo: 'REGISTRADA', usuarioId: 7, comentario: null, fecha: '2026-12-07T10:00:00' },
      { estadoAnterior: 'REGISTRADA', estadoNuevo: 'VALIDADA', usuarioId: 8, comentario: 'Conforme', fecha: '2026-12-07T12:00:00' },
    ]);
    fixture.detectChanges();

    const items = fixture.nativeElement.querySelectorAll('[data-testid="timeline"] li');
    expect(items.length).toBe(2);
    expect(items[0].textContent).toContain('Registrada');
    expect(items[0].textContent).toContain('07/12/2026 10:00');
    expect(items[0].textContent).toContain('Usuario #7');
    expect(items[1].textContent).toContain('Registrada');
    expect(items[1].textContent).toContain('Validada');
    expect(items[1].textContent).toContain('Conforme');
  });

  it('muestra el mensaje del backend cuando la merma no existe (404)', () => {
    const { fixture, http } = crear('99');
    http
      .expectOne('/api/waste/mermas/99/historial')
      .flush({ detail: 'No existe la merma 99' }, { status: 404, statusText: 'Not Found' });
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('No existe la merma 99');
    expect(fixture.nativeElement.querySelector('[data-testid="timeline"]')).toBeNull();
  });

  it('muestra un mensaje genérico si el error no trae detalle', () => {
    const { fixture, http } = crear('10');
    http.expectOne('/api/waste/mermas/10/historial').error(new ProgressEvent('error'));
    fixture.detectChanges();

    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('No se pudo cargar el historial');
  });

  it('avisa cuando todavía no hay eventos', () => {
    const { fixture, http } = crear('10');
    http.expectOne('/api/waste/mermas/10/historial').flush([]);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('todavía no tiene eventos');
  });

  it('con un id inválido muestra error y no llama al backend', () => {
    const { fixture, http } = crear('abc');
    fixture.detectChanges();

    http.expectNone((r) => r.url.includes('/historial'));
    expect(fixture.nativeElement.querySelector('[role="alert"]').textContent).toContain('no es válido');
  });
});
