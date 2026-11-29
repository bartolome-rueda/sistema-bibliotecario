import { Component, input, output } from '@angular/core';

@Component({
  selector: 'app-dialogo-confirmacion',
  imports: [],
  templateUrl: './dialogo-confirmacion.html',
})
export class DialogoConfirmacion {

  mensaje = input<string>('¿Está seguro de realizar esta operación?');

  aceptar = output<void>();
  cancelar = output<void>();

  onAceptar(): void {
    this.aceptar.emit();
  }

  onCancelar(): void {
    this.cancelar.emit();
  }
}
