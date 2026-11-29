import { Component, effect, HostListener, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { UserMenu } from '../user-menu/user-menu';
import { AuthService } from '../../../features/services/auth.service';
import { RolesService } from '../../../features/services/roles.service';
import { Rol } from '../../../features/model/rol.model';


@Component({
  selector: 'app-header',
  imports: [FormsModule, UserMenu],
  templateUrl: './header.html',
  styleUrl: './header.css',
})
export class Header {

  private authService = inject(AuthService);
  private rolesService = inject(RolesService);

  fechaLiteral: string;
  roles: Rol[] = [];
  rolSeleccionado: number | null = null;
  mostrarUserMenu = false;
  autenticacionActiva = false;

  constructor() {
    this.fechaLiteral = new Intl.DateTimeFormat(
        'es-ES',
        {
          day: '2-digit',
          month: 'long',
          year: 'numeric'
        }
      ).format(new Date());
 
    effect(() => {

      const login =
        this.authService.usuarioActual();
      this.cargarRoles(login);
      });
  }
  abrirUserMenu(): void {
    this.mostrarUserMenu = true;
  }
  cerrarUserMenu(): void {
  if (this.autenticacionActiva) {
    return;
  }

  this.mostrarUserMenu = false;
}
cambiarEstadoAutenticacion(activa: boolean): void {
  this.autenticacionActiva = activa;

  if (!activa) {
    this.mostrarUserMenu = false;
  }
}
  alternarUserMenu(): void {
  if (this.autenticacionActiva) {
    return;
  }
  this.mostrarUserMenu = !this.mostrarUserMenu;
}
@HostListener('document:click')
cerrarUserMenuAlHacerClickFuera(): void {
  if (this.autenticacionActiva) {
    return;
  }

  this.mostrarUserMenu = false;
}

  cambiarRol(
    codr: number | null
  ): void {
    this.rolesService.seleccionarRol(codr);
  }

  cargarRoles(
    login: string | null
  ): void {

    if (!login) {
      this.roles = [];
      this.rolSeleccionado = null;
      this.rolesService.limpiar();
      return;
    }


    this.rolesService
      .obtenerRolesPorUsuario(login)
      .subscribe({
        next: (roles) => {
          this.roles = roles;
          if (roles.length > 0) {
            const guardado = this.rolesService.rolGuardado();
            this.rolSeleccionado =
              roles.some(r => r.codr === guardado) ? guardado : roles[0].codr;
            this.rolesService
              .seleccionarRol(
                this.rolSeleccionado
              );
          } else {
            this.rolesService.limpiar();
          }
        },

        error: (error) => {
          console.error(
            'Error obteniendo roles:',
            error
          );

          this.roles = [];
          this.rolSeleccionado = null;
          this.rolesService.limpiar();
        }
      });
  }
}