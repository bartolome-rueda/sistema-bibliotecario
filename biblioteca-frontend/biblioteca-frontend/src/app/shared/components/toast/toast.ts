import { Component, inject } from '@angular/core';
import { NotificacionesService } from '../../services/notificaciones.service';

@Component({
  selector: 'app-toast',
  imports: [],
  templateUrl: './toast.html',
  styleUrl: './toast.css',
})
export class Toast {

  private notificacionesService = inject(NotificacionesService);
  toasts = this.notificacionesService.toasts;
  cerrar(id: number): void {
    this.notificacionesService.cerrar(id);
  }
}
