import { Component, effect, inject } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterOutlet } from '@angular/router';

import { Header } from '../header/header';
import { Sidebar } from '../sidebar/sidebar';
import { AvisoSesion } from '../aviso-sesion/aviso-sesion';
import { Toast } from '../../../shared/components/toast/toast';
import { NotificacionesService } from '../../../shared/services/notificaciones.service';

const AVISOS: Record<string, string> = {
  sesion: 'Debe conectarse al sistema para acceder a esa página. Use el icono de usuario para conectarse.',
  permiso: 'No tiene permiso para acceder a esa página con el rol seleccionado.',
  ruta: 'La página solicitada no existe.'
};

@Component({
  selector: 'app-layout',
  imports: [RouterOutlet, Header, Sidebar, Toast, AvisoSesion],
  templateUrl: './layout.html',
  styleUrl: './layout.css',
})
export class Layout {

  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private notificaciones = inject(NotificacionesService);
  private params = toSignal(this.route.queryParamMap);

  constructor() {
    effect(() => {
      const motivo = this.params()?.get('aviso');
      const mensaje = motivo ? AVISOS[motivo] : undefined;
      if (!mensaje) {
        return;
      }

      this.notificaciones.mostrar(mensaje, 'error');
      this.router.navigate([], {
        relativeTo: this.route,
        queryParams: { aviso: null },
        queryParamsHandling: 'merge',
        replaceUrl: true
      });
    });
  }
}
