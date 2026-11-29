import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { RolesService } from '../../services/roles.service';
import { MenuProceso } from '../../model/menu-proceso.model';

export interface ProcesoMenu {
  codp: number;
  nombreProceso: string;
  enlace: string;
}

export interface GrupoMenu {
  codm: number;
  nombreMenu: string;
  procesos: ProcesoMenu[];
}

@Component({
  selector: 'app-menu-principal',
  imports: [RouterLink, RouterLinkActive],
  templateUrl: './menu-principal.html',
  styleUrl: './menu-principal.css',
})
export class MenuPrincipal {

  private rolesService = inject(RolesService);
  private menusPlano = this.rolesService.menus;

  grupos = computed<GrupoMenu[]>(() => {
    const mapa = new Map<number, GrupoMenu>();
    for (const item of this.menusPlano()) {
      if (!mapa.has(item.codm)) {
        mapa.set(item.codm, {
          codm: item.codm,
          nombreMenu: item.nombreMenu,
          procesos: []
        });
      }

      mapa.get(item.codm)!.procesos.push({
        codp: item.codp,
        nombreProceso: item.nombreProceso,
        enlace: item.enlace
      });
    }

    return Array.from(mapa.values());
  });

  private gruposAbiertos = signal<Set<number>>(new Set());
  estaAbierto(codm: number): boolean {
    return this.gruposAbiertos().has(codm);
  }

  alternarGrupo(codm: number): void {
    const abiertos = new Set(this.gruposAbiertos());
    if (abiertos.has(codm)) {
      abiertos.delete(codm);
    } else {
      abiertos.add(codm);
    }

    this.gruposAbiertos.set(abiertos);
  }
}
