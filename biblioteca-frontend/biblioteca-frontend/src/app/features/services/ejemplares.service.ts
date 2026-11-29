import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Ejemplar } from '../model/ejemplar.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class EjemplaresService {

  private apiUrl = `${environment.apiUrl}/ejemplares`;
  private http = inject(HttpClient);

  listarPorTexto(codt: number, estado: 'activos' | 'bajas'): Observable<Ejemplar[]> {
    return this.http.get<Ejemplar[]>(this.apiUrl, { params: { codt, estado } });
  }

  registrar(ejemplar: Partial<Ejemplar>): Observable<Ejemplar> {
    return this.http.post<Ejemplar>(this.apiUrl, ejemplar);
  }

  modificar(codinvAnterior: number, codinvNuevo: number): Observable<Ejemplar> {
    return this.http.put<Ejemplar>(`${this.apiUrl}/${codinvAnterior}`, { codinv: codinvNuevo });
  }

  eliminar(codinv: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codinv}/eliminar`, {});
  }

  habilitar(codinv: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codinv}/habilitar`, {});
  }
}
