import { RouterLink } from '@angular/router';
import { Component, HostBinding, HostListener, OnInit, inject } from '@angular/core';
import { MenuPrincipal } from '../../../features/components/menu-principal/menu-principal';
import { RolesService } from '../../../features/services/roles.service';
import { AuthService } from '../../../features/services/auth.service';

const UMBRAL_CIERRE_AUTOMATICO = 900;

@Component({
  selector: 'app-sidebar',
  imports: [MenuPrincipal, RouterLink],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar implements OnInit {

  private rolesService = inject(RolesService);
  private authService = inject(AuthService);

  menus = this.rolesService.menus;
  mostrarMenu = false;

  usuarioConectado = this.authService.usuarioActual;
  @HostBinding('class.menu-abierto')
  get menuAbierto(): boolean {
    return this.mostrarMenu;
  }

  ngOnInit(): void {
    if (window.innerWidth <= UMBRAL_CIERRE_AUTOMATICO) {
      this.mostrarMenu = false;
    }
  }

  alternarMenu(): void {
    this.mostrarMenu = !this.mostrarMenu;
  }

  @HostListener('window:resize')
  cerrarAlAchicarPantalla(): void {
    if (window.innerWidth <= UMBRAL_CIERRE_AUTOMATICO && this.mostrarMenu) {
      this.mostrarMenu = false;
    }
  }
}