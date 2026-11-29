import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { MenuGestion } from '../model/seguridad.model';

@Injectable({ providedIn: 'root' })
export class MenusGestionService {
  private apiUrl = `${environment.apiUrl}/gestion-menus`;
  private http = inject(HttpClient);
  
  listar(filtro: string, estado: string): Observable<MenuGestion[]> {
    let params = new HttpParams().set('estado', estado);
    if (filtro.trim()) {
      params = params.set('filtro', filtro.trim());
    }

    return this.http.get<MenuGestion[]>(this.apiUrl, { params });
  }

  registrar(nombre: string): Observable<MenuGestion> {
    return this.http.post<MenuGestion>(this.apiUrl, { nombre });
  }

  modificar(codm: number, nombre: string): Observable<MenuGestion> {
    return this.http.put<MenuGestion>(`${this.apiUrl}/${codm}`, { nombre });
  }

  eliminar(codm: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codm}/eliminar`, {});
  }

  habilitar(codm: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codm}/habilitar`, {});
  }
}
