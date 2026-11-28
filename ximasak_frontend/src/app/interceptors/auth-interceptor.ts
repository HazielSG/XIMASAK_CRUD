import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth';

// Agrega el JWT y cierra la sesión si el backend rechaza el token (401).
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const auth = inject(AuthService);
  const esLogin = req.url.endsWith('/auth/login');
  const token = auth.token();

  const peticion = token && !esLogin
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(peticion).pipe(
    catchError((error) => {
      if (error.status === 401 && !esLogin && auth.logueado()) {
        auth.logout(
          'Tu sesión expiró porque tu usuario fue desactivado por el administrador o la sesión dejó de ser válida. Inicia sesión nuevamente.'
        );
      }
      return throwError(() => error);
    })
  );
};
