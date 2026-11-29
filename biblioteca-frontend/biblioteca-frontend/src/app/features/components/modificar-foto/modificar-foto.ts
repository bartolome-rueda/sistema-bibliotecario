import { Component, inject, output } from '@angular/core';

import { FotosService } from '../../services/fotos.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-modificar-foto',
  imports: [],
  templateUrl: './modificar-foto.html',
  styleUrl: './modificar-foto.css',
})
export class ModificarFoto {

  private fotosService = inject(FotosService);
  private authService = inject(AuthService);

  cancelar = output<void>();
  fotoModificada = output<string>();

  nombreArchivo = '';
  fotoSeleccionada: File | null = null;
  mensajeError = '';
  subiendo = false;

  seleccionarFoto(event: Event): void {

    const input = event.target as HTMLInputElement;

    if (input.files && input.files.length > 0) {
      this.fotoSeleccionada = input.files[0];
      this.nombreArchivo = this.fotoSeleccionada.name;
      this.mensajeError = '';
    }
  }

  modificar(): void {

    if (!this.fotoSeleccionada) {
      this.mensajeError = 'Selecciona una imagen primero.';
      return;
    }

    const codper = this.authService.obtenerCodper();

    if (!codper) {
      this.mensajeError = 'No hay una sesión activa.';
      return;
    }

    this.subiendo = true;

    this.fotosService.subir(codper, this.fotoSeleccionada).subscribe({
      next: (respuesta) => {
        this.subiendo = false;
        this.fotoModificada.emit(respuesta.foto);
        this.cancelar.emit();
      },
      error: (error) => {
        this.subiendo = false;
        console.error(error);
        this.mensajeError = 'No se pudo subir la foto. Intenta con otra imagen.';
      }
    });
  }

  cancelarOperacion(): void {
    this.cancelar.emit();
  }
}
