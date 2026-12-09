import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { Rol } from './auth.models';
import { AuthService } from './auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.autenticado() ? true : inject(Router).createUrlTree(['/login']);
};

/** Protege una ruta por rol (HU02). El backend valida lo mismo con @PreAuthorize. */
export const rolGuard =
  (roles: readonly Rol[]): CanActivateFn =>
  () => {
    const auth = inject(AuthService);
    return auth.tieneRol(roles) ? true : inject(Router).createUrlTree(['/403']);
  };
