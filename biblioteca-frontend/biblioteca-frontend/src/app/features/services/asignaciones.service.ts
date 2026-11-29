import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { Hijo, ModoAsignacion, Padre } from '../model/asignacion.model';

@Injectable({ providedIn: 'root' })
export class AsignacionesService {

  private apiUrl = `${environment.apiUrl}/asignaciones`;
  private http = inject(HttpClient);
  private url(tipo: string, padre?: string, hijo?: number): string {
    let url = `${this.apiUrl}/${tipo}`;
    if (padre !== undefined) {
      url += `/${encodeURIComponent(padre)}`;
    }
    if (hijo !== undefined) {
      url += `/${hijo}`;
    }
    return url;
  }

  padres(tipo: string, filtro: string): Observable<Padre[]> {

    let params = new HttpParams();
    if (filtro.trim()) {
      params = params.set('filtro', filtro.trim());
    }

    return this.http.get<Padre[]>(`${this.url(tipo)}/padres`, { params });
  }

  hijos(tipo: string, padre: string, filtro: string, modo: ModoAsignacion): Observable<Hijo[]> {

    let params = new HttpParams().set('modo', modo);
    if (filtro.trim()) {
      params = params.set('filtro', filtro.trim());
    }

    return this.http.get<Hijo[]>(`${this.url(tipo, padre)}/hijos`, { params });
  }

  asignar(tipo: string, padre: string, hijo: number): Observable<void> {
    return this.http.put<void>(this.url(tipo, padre, hijo), {});
  }

  quitar(tipo: string, padre: string, hijo: number): Observable<void> {
    return this.http.delete<void>(this.url(tipo, padre, hijo));
  }
}
