import { Routes } from '@angular/router';

import { authGuard, rolGuard } from './core/auth/auth.guard';
import { Forbidden } from './features/forbidden/forbidden';
import { Login } from './features/login/login';
import { Placeholder } from './features/placeholder/placeholder';
import { Shell } from './layout/shell/shell';

export const routes: Routes = [
  { path: 'login', component: Login },
  {
    path: '',
    component: Shell,
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'mermas/registro' },
      {
        path: 'mermas/registro',
        canActivate: [rolGuard(['OPERADOR', 'SUPERVISOR', 'JEFE'])],
        loadComponent: () => import('./features/mermas/registro/registro-merma').then((m) => m.RegistroMerma),
      },
      {
        path: 'mermas/bandeja',
        canActivate: [rolGuard(['SUPERVISOR', 'JEFE'])],
        component: Placeholder,
        data: { titulo: 'Bandeja de mermas', hu: 'HU04 validar · HU05 aprobar', responsable: 'Alex Tasilla' },
      },
      {
        path: 'mermas/:id/historial',
        component: Placeholder,
        data: { titulo: 'Historial de la merma', hu: 'HU11', responsable: 'Angel Esteban' },
      },
      {
        path: 'inventario/ajustes',
        canActivate: [rolGuard(['OPERADOR', 'SUPERVISOR'])],
        component: Placeholder,
        data: { titulo: 'Ajuste de inventario', hu: 'HU06', responsable: 'Onil Verano' },
      },
      {
        path: 'reposicion',
        canActivate: [rolGuard(['JEFE'])],
        component: Placeholder,
        data: { titulo: 'Reposición', hu: 'HU07 · HU08 · HU09', responsable: 'Mario Andia' },
      },
      {
        path: 'indicadores/mermas',
        canActivate: [rolGuard(['JEFE', 'GERENTE'])],
        component: Placeholder,
        data: { titulo: 'Dashboard de mermas', hu: 'HU10', responsable: 'Angel Esteban' },
      },
      { path: '403', component: Forbidden },
    ],
  },
  { path: '**', redirectTo: '' },
];
