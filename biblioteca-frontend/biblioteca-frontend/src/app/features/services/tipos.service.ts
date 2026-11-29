import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Tipo } from '../model/tipo.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class TiposService {

  private apiUrl = `${environment.apiUrl}/tipos`;
  private http = inject(HttpClient);

  listar(estado: 'activos' | 'bajas' | 'todos'): Observable<Tipo[]> {
    return this.http.get<Tipo[]>(this.apiUrl, { params: { estado } });
  }

  buscar(filtro: string, estado: 'activos' | 'bajas' | 'todos'): Observable<Tipo[]> {
    return this.http.get<Tipo[]>(`${this.apiUrl}/buscar`, { params: { filtro, estado } });
  }

  registrar(tipo: Partial<Tipo>): Observable<Tipo> {
    return this.http.post<Tipo>(this.apiUrl, tipo);
  }

  modificar(codtipo: number, tipo: Partial<Tipo>): Observable<Tipo> {
    return this.http.put<Tipo>(`${this.apiUrl}/${codtipo}`, tipo);
  }

  eliminar(codtipo: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codtipo}/eliminar`, {});
  }

  habilitar(codtipo: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codtipo}/habilitar`, {});
  }
}
