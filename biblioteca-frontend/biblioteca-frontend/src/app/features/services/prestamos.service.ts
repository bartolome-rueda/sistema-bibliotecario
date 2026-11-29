import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import {
  DetallePrestamo,
  EjemplarLibre,
  Estudiante,
  EstadoFiltro,
  Prestamo,
  PrestamoRequest
} from '../model/circulacion.model';

@Injectable({ providedIn: 'root' })
export class PrestamosService {

  private apiUrl = `${environment.apiUrl}/prestamos`;

  private http = inject(HttpClient);

  listar(filtros: {
    inicio?: string;
    fin?: string;
    estudiante?: string;
    estado: EstadoFiltro;
  }): Observable<Prestamo[]> {

    let params = new HttpParams().set('estado', filtros.estado);

    if (filtros.inicio) { params = params.set('inicio', filtros.inicio); }
    if (filtros.fin) { params = params.set('fin', filtros.fin); }
    if (filtros.estudiante?.trim()) { params = params.set('estudiante', filtros.estudiante.trim()); }

    return this.http.get<Prestamo[]>(this.apiUrl, { params });
  }

  detalle(codp: number): Observable<DetallePrestamo[]> {
    return this.http.get<DetallePrestamo[]>(`${this.apiUrl}/${codp}/detalle`);
  }

  listarEstudiantes(): Observable<Estudiante[]> {
    return this.http.get<Estudiante[]>(`${environment.apiUrl}/estudiantes`);
  }

  listarEjemplaresLibres(): Observable<EjemplarLibre[]> {
    return this.http.get<EjemplarLibre[]>(`${environment.apiUrl}/ejemplares/libres`);
  }

  registrar(request: PrestamoRequest): Observable<Prestamo> {
    return this.http.post<Prestamo>(this.apiUrl, request);
  }

  eliminar(codp: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codp}/eliminar`, {});
  }
}
