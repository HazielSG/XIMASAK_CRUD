import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService, Rol } from '../services/auth';

// Exige haber iniciado sesion
export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  return auth.logueado() ? true : router.createUrlTree(['/login']);
};

// Exige haber iniciado sesion y tener uno de los roles indicados
export const rolGuard = (...roles: Rol[]): CanActivateFn => () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (!auth.logueado()) {
    return router.createUrlTree(['/login']);
  }
  return auth.tieneRol(...roles) ? true : router.createUrlTree([auth.rutaInicio()]);
};
