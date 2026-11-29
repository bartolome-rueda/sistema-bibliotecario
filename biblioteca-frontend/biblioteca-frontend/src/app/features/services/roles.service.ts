import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Rol } from '../model/rol.model';
import { MenuProceso } from '../model/menu-proceso.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class RolesService {

  private apiUrl = environment.apiUrl;
  private http = inject(HttpClient);

  private rolSeleccionadoSignal = signal<number | null>(null);
  private menusSignal = signal<MenuProceso[]>([]);

  rolSeleccionado = this.rolSeleccionadoSignal.asReadonly();
  menus = this.menusSignal.asReadonly();

  obtenerRolesPorUsuario(login: string): Observable<Rol[]> {
    return this.http.get<Rol[]>(
      `${this.apiUrl}/roles/usuario/${login}`
    );
  }

  obtenerMenusPorRol(codr: number): Observable<MenuProceso[]> {
    return this.http.get<MenuProceso[]>(
      `${this.apiUrl}/roles/menus/${codr}`
    );
  }

  rolGuardado(): number | null {
    const guardado = sessionStorage.getItem('rol');
    return guardado ? Number(guardado) : null;
  }

  restaurarSesion(): Promise<void> {
    const codr = this.rolGuardado();
    if (codr === null || !sessionStorage.getItem('token')) {
      return Promise.resolve();
    }

    return new Promise<void>((resolver) => {
      this.obtenerMenusPorRol(codr).subscribe({
        next: (menus) => {
          this.rolSeleccionadoSignal.set(codr);
          this.menusSignal.set(menus);
          resolver();
        },
        error: () => resolver()
      });
    });
  }

  seleccionarRol(codr: number | null): void {

    this.rolSeleccionadoSignal.set(codr);

    if (codr === null) {
      sessionStorage.removeItem('rol');
    } else {
      sessionStorage.setItem('rol', String(codr));
    }

    if (codr === null) {
      this.menusSignal.set([]);
      return;
    }

    this.obtenerMenusPorRol(codr).subscribe({
      next: (menus) => {
        this.menusSignal.set(menus);
      },
      error: (error) => {
        console.error('Error obteniendo menús:', error);
        this.menusSignal.set([]);
      }
    });
  }

  limpiar(): void {
    sessionStorage.removeItem('rol');
    this.rolSeleccionadoSignal.set(null);
    this.menusSignal.set([]);
  }
}