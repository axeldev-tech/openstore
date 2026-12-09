import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-forbidden',
  imports: [RouterLink],
  template: `
    <section class="page">
      <h1>Acceso denegado</h1>
      <p class="muted">Su rol en la tienda activa no tiene permiso para esta opción.</p>
      <a routerLink="/">Volver al inicio</a>
    </section>
  `,
})
export class Forbidden {}
