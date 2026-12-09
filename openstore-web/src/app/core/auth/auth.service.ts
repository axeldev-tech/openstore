import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';

import { Rol, Sesion, SesionIniciada } from './auth.models';

const STORAGE_KEY = 'openstore.sesion';

/**
 * Sesión del usuario (JWT con tienda activa y rol).
 * TODO(HU01, Onil): selector de tienda cuando el usuario tiene varias (volver a llamar a login con tiendaId)
 * y mensaje de cuenta bloqueada tras 5 intentos.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly sesion = signal<Sesion | null>(this.leerSesionGuardada());

  readonly usuario = computed(() => this.sesion()?.username ?? null);
  readonly rol = computed<Rol | null>(() => this.sesion()?.rol ?? null);
  readonly tiendaActiva = computed(() => {
    const s = this.sesion();
    return s?.tiendas.find((t) => t.id === s.tiendaId) ?? null;
  });
  readonly autenticado = computed(() => {
    const s = this.sesion();
    return s !== null && s.expiraEn > Date.now();
  });

  login(username: string, password: string, tiendaId?: number): Observable<SesionIniciada> {
    return this.http
      .post<SesionIniciada>('/api/auth/login', { username, password, tiendaId })
      .pipe(
        tap((r) => {
          const sesion: Sesion = { ...r, username, expiraEn: Date.now() + r.expiraEnSegundos * 1000 };
          localStorage.setItem(STORAGE_KEY, JSON.stringify(sesion));
          this.sesion.set(sesion);
        }),
      );
  }

  logout(): void {
    localStorage.removeItem(STORAGE_KEY);
    this.sesion.set(null);
  }

  token(): string | null {
    return this.autenticado() ? this.sesion()!.token : null;
  }

  tieneRol(roles: readonly Rol[]): boolean {
    const rol = this.rol();
    return rol !== null && roles.includes(rol);
  }

  private leerSesionGuardada(): Sesion | null {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? (JSON.parse(raw) as Sesion) : null;
    } catch {
      return null;
    }
  }
}
