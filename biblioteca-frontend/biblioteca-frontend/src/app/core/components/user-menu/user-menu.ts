import { Router } from '@angular/router';
import { Component, computed, inject, output } from '@angular/core';

import { ModificarFoto } from '../../../features/components/modificar-foto/modificar-foto';
import { Autenticacion } from '../../../features/components/autenticacion/autenticacion';
import { AuthService } from '../../../features/services/auth.service';
import { RolesService } from '../../../features/services/roles.service';
import { FotosService } from '../../../features/services/fotos.service';

const FOTO_POR_DEFECTO = '/img/UserB.png';

@Component({
  selector: 'app-user-menu',
  imports: [Autenticacion, ModificarFoto],
  templateUrl: './user-menu.html',
  styleUrl: './user-menu.css',
})
export class UserMenu {

  private authService = inject(AuthService);
  private rolesService = inject(RolesService);
  private fotosService = inject(FotosService);
  private router = inject(Router);

  mostrarAutentificacion = false;
  mostrarModificarFoto = false;
  autenticacionActiva = output<boolean>();

  fotoUsuario = computed(() =>
    this.fotosService.urlFoto(this.authService.fotoUsuario()) ?? FOTO_POR_DEFECTO
  );

  get estaConectado(): boolean {
    return this.authService.estaAutenticado();
  }
  get usuarioActual(): string {
  return this.authService.nombreUsuario()
    ?? 'Invitado';
}
  abrirAutentificacion(): void {
    this.mostrarAutentificacion = true;
    this.autenticacionActiva.emit(true);
  }

  cerrarAutentificacion(): void {
    this.mostrarAutentificacion = false;
    this.autenticacionActiva.emit(false);
  }

  desconectar(): void {
    this.authService.logout();
    this.rolesService.limpiar();
    this.router.navigateByUrl('/');
  }

  modificarFoto(): void {
    this.mostrarModificarFoto = true;
  }

  cerrarModificarFoto(): void {
    this.mostrarModificarFoto = false;
  }
  actualizarFoto(foto: string): void {
    this.authService.actualizarFotoUsuario(foto);
  }
}
