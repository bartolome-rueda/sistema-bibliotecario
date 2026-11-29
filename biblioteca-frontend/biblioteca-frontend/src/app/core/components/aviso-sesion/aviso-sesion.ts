import { Component, inject } from '@angular/core';
import { AuthService } from '../../../features/services/auth.service';
import { DialogoConfirmacion } from '../../../shared/components/dialogo-confirmacion/dialogo-confirmacion';

@Component({
  selector: 'app-aviso-sesion',
  imports: [DialogoConfirmacion],
  templateUrl: './aviso-sesion.html',
})
export class AvisoSesion {
  protected authService = inject(AuthService);
  renovar(): void {
    this.authService.renovarDesdeAviso();
  }
  cerrar(): void {
    this.authService.cerrarAviso();
  }
}
