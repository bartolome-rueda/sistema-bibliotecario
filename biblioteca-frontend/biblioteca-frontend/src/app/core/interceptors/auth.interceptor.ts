import { HttpErrorResponse, HttpHandlerFn, HttpInterceptorFn, HttpRequest } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, of, switchMap, throwError } from 'rxjs';

import { AuthService } from '../../features/services/auth.service';
import { RolesService } from '../../features/services/roles.service';
import { NotificacionesService } from '../../shared/services/notificaciones.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {

  const authService = inject(AuthService);
  const esLogin = req.url.includes('/auth/login');
  const esRenovar = req.url.includes('/auth/renovar');

  if (!esLogin && !esRenovar && authService.debeRenovar()) {
    return authService.renovarToken().pipe(
      catchError(() => of(undefined)), 
      switchMap(() => enviar(req, next))
    );
  }
  return enviar(req, next);
};


function enviar(req: HttpRequest<unknown>, next: HttpHandlerFn) {
  const router = inject(Router);
  const authService = inject(AuthService);
  const rolesService = inject(RolesService);
  const notificaciones = inject(NotificacionesService);
  const token = sessionStorage.getItem('token');
  const esLogin = req.url.includes('/auth/login');
  const peticion = token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;
  return next(peticion).pipe(
    catchError((error: HttpErrorResponse) => {
      if (!esLogin) {
        if (error.status === 401 && sessionStorage.getItem('token')) {
          authService.logout();
          rolesService.limpiar();
          notificaciones.mostrar('Su sesión venció. Inicie sesión nuevamente.', 'error');
          router.navigateByUrl('/');
        }
        if (error.status === 403) {
          notificaciones.mostrar('No tiene permiso para realizar esta operación.', 'error');
        }
      }
      return throwError(() => error);
    })
  );
}
