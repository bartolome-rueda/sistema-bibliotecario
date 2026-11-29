import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import {
  DetalleDevolucion,
  Devolucion,
  DevolucionRequest,
  EstadoFiltro,
  EstadoPrestamoFiltro,
  Prestamo
} from '../model/circulacion.model';

@Injectable({ providedIn: 'root' })
export class DevolucionesService {

  private apiUrl = `${environment.apiUrl}/devoluciones`;

  private http = inject(HttpClient);
  listarPrestamos(filtros: {
    inicio?: string;
    fin?: string;
    estudiante?: string;
    codinv?: string;
    estado: EstadoPrestamoFiltro;
  }): Observable<Prestamo[]> {

    let params = new HttpParams().set('estado', filtros.estado);

    if (filtros.inicio) { params = params.set('inicio', filtros.inicio); }
    if (filtros.fin) { params = params.set('fin', filtros.fin); }
    if (filtros.estudiante?.trim()) { params = params.set('estudiante', filtros.estudiante.trim()); }
    if (filtros.codinv?.trim()) { params = params.set('codinv', filtros.codinv.trim()); }

    return this.http.get<Prestamo[]>(`${this.apiUrl}/prestamos`, { params });
  }

  registrar(request: DevolucionRequest): Observable<Devolucion> {
    return this.http.post<Devolucion>(this.apiUrl, request);
  }

  listar(filtros: {
    inicio?: string;
    fin?: string;
    estudiante?: string;
    estado: EstadoFiltro;
  }): Observable<Devolucion[]> {

    let params = new HttpParams().set('estado', filtros.estado);
    if (filtros.inicio) { params = params.set('inicio', filtros.inicio); }
    if (filtros.fin) { params = params.set('fin', filtros.fin); }
    if (filtros.estudiante?.trim()) { params = params.set('estudiante', filtros.estudiante.trim()); }
    return this.http.get<Devolucion[]>(this.apiUrl, { params });
  }

  detalle(codd: number): Observable<DetalleDevolucion[]> {
    return this.http.get<DetalleDevolucion[]>(`${this.apiUrl}/${codd}/detalle`);
  }

  anular(codd: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codd}/anular`, {});
  }
}
