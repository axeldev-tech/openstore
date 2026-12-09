import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { SesionIniciada } from './auth.models';
import { AuthService } from './auth.service';

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  const respuesta: SesionIniciada = {
    token: 'jwt',
    expiraEnSegundos: 3600,
    tiendaId: 1,
    rol: 'JEFE',
    tiendas: [
      { id: 1, codigo: 'T001', nombre: 'Tienda Centro', rol: 'JEFE' },
      { id: 2, codigo: 'T002', nombre: 'Tienda Norte', rol: 'SUPERVISOR' },
    ],
  };

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('guarda la sesión con la tienda activa y el rol al iniciar sesión', () => {
    service.login('jefe1', 'OpenStore123!').subscribe();
    http.expectOne('/api/auth/login').flush(respuesta);

    expect(service.autenticado()).toBe(true);
    expect(service.token()).toBe('jwt');
    expect(service.tiendaActiva()?.codigo).toBe('T001');
    expect(service.tieneRol(['JEFE'])).toBe(true);
    expect(service.tieneRol(['OPERADOR'])).toBe(false);
  });

  it('logout elimina la sesión', () => {
    service.login('jefe1', 'OpenStore123!').subscribe();
    http.expectOne('/api/auth/login').flush(respuesta);

    service.logout();

    expect(service.autenticado()).toBe(false);
    expect(service.token()).toBeNull();
  });
});
