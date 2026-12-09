import { Component, computed, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { AuthService } from '../../core/auth/auth.service';
import { MENU } from '../../core/menu/menu';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './shell.html',
  styleUrl: './shell.scss',
})
export class Shell {
  protected readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** HU02: solo las opciones del rol que el usuario tiene en la tienda activa. */
  readonly opciones = computed(() => MENU.filter((o) => this.auth.tieneRol(o.roles)));

  salir(): void {
    this.auth.logout();
    this.router.navigate(['/login']);
  }
}
