import { Component, inject, output } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-autenticacion',
  imports: [FormsModule],
  templateUrl: './autenticacion.html',
  styleUrl: './autenticacion.css',
})
export class Autenticacion {
  usuario: string = '';
  password: string = '';
  mensaje: string = '';
  loginExitoso: boolean = false;
  cancelarAutentificacion = output<void>();
  private authService = inject(AuthService);
  aceptar(): void {

  if (this.loginExitoso) {
    this.cancelarAutentificacion.emit();
    return;
  }

  this.mensaje = '';
  if (!this.usuario.trim() || !this.password.trim()) {
    this.mensaje = 'Debe ingresar usuario y password.';
    return;
  }

  this.authService.login({
    login: this.usuario,
    passwd: this.password
  }).subscribe({
    next: (respuesta) => {
      this.loginExitoso = true;
      this.mensaje = `Inicio de sesión exitoso. Bienvenido ${respuesta.login}.`;
    },

    error: (error) => {
      console.error('Error de autenticación:', error);
      this.loginExitoso = false;
      if (error.status === 0) {
        this.mensaje = 'No se pudo conectar con el servidor.';
      } else if (error.status === 401 && typeof error.error === 'string' && error.error.trim()) {
        this.mensaje = error.error;
      } else if (error.status === 401) {
        this.mensaje = 'Usuario o password incorrectos.';
      } else {
        this.mensaje = `Error del servidor (${error.status}). Revise la consola del backend.`;
      }
    }
  });
}

  cancelar(): void {
    this.usuario = '';
    this.password = '';
    this.mensaje = '';
    this.cancelarAutentificacion.emit();
  }

}