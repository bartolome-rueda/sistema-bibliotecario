import { CanActivateFn, Router } from '@angular/router';
import { inject } from '@angular/core';

import { AuthService } from '../../features/services/auth.service';
import { RolesService } from '../../features/services/roles.service';
import { NotificacionesService } from '../../shared/services/notificaciones.service';

const normalizar = (enlace: string): string =>
  '/' + enlace.trim().replace(/^\/+/, '').replace(/\/+$/, '');

const MSG_SESION = 'Debe conectarse al sistema para acceder a esa página. Use el icono de usuario para conectarse.';
const MSG_PERMISO = 'No tiene permiso para acceder a esa página con el rol seleccionado.';

export const authGuard: CanActivateFn = (_route, state) => {
  const authService = inject(AuthService);
  const rolesService = inject(RolesService);
  const notificaciones = inject(NotificacionesService);
  const router = inject(Router);
  if (!authService.estaAutenticado()) {
    notificaciones.mostrar(MSG_SESION, 'error');
    return router.createUrlTree(['/']);
  }

  const ruta = normalizar(state.url.split(/[?#]/)[0]);
  const permitido = rolesService
    .menus()
    .some(m => normalizar(m.enlace) === ruta);

  if (permitido) {
    return true;
  }
  
  notificaciones.mostrar(MSG_PERMISO, 'error');
  return router.createUrlTree(['/']);
};