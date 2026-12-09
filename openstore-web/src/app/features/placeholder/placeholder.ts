import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

/** Pantalla pendiente: cada responsable la reemplaza por su componente (ver data de la ruta en app.routes.ts). */
@Component({
  selector: 'app-placeholder',
  template: `
    <section class="page">
      <h1>{{ data['titulo'] }}</h1>
      <div class="card">
        <p><strong>{{ data['hu'] }}</strong> · Responsable: {{ data['responsable'] }}</p>
        <p class="muted">Pendiente de implementar. Seguir el patrón de Registrar merma (HU03).</p>
      </div>
    </section>
  `,
})
export class Placeholder {
  protected readonly data = inject(ActivatedRoute).snapshot.data;
}
