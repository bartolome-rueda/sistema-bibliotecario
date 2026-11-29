import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { RolGestion } from '../model/seguridad.model';

@Injectable({ providedIn: 'root' })
export class RolesGestionService {

  private apiUrl = `${environment.apiUrl}/gestion-roles`;

  private http = inject(HttpClient);

  listar(filtro: string, estado: string): Observable<RolGestion[]> {

    let params = new HttpParams().set('estado', estado);

    if (filtro.trim()) {
      params = params.set('filtro', filtro.trim());
    }

    return this.http.get<RolGestion[]>(this.apiUrl, { params });
  }

  registrar(nombre: string): Observable<RolGestion> {
    return this.http.post<RolGestion>(this.apiUrl, { nombre });
  }

  modificar(codr: number, nombre: string): Observable<RolGestion> {
    return this.http.put<RolGestion>(`${this.apiUrl}/${codr}`, { nombre });
  }

  eliminar(codr: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codr}/eliminar`, {});
  }

  habilitar(codr: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codr}/habilitar`, {});
  }
}
