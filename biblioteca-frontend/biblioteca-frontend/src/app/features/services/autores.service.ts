import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Autor } from '../model/autor.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class AutoresService {

  private apiUrl = `${environment.apiUrl}/autores`;
  private http = inject(HttpClient);

  listar(estado: 'activos' | 'bajas' | 'todos'): Observable<Autor[]> {
    return this.http.get<Autor[]>(this.apiUrl, { params: { estado } });
  }

  buscar(filtro: string, estado: 'activos' | 'bajas' | 'todos'): Observable<Autor[]> {
    return this.http.get<Autor[]>(`${this.apiUrl}/buscar`, { params: { filtro, estado } });
  }

  registrar(autor: Partial<Autor>): Observable<Autor> {
    return this.http.post<Autor>(this.apiUrl, autor);
  }

  modificar(coda: number, autor: Partial<Autor>): Observable<Autor> {
    return this.http.put<Autor>(`${this.apiUrl}/${coda}`, autor);
  }

  eliminar(coda: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${coda}/eliminar`, {});
  }

  habilitar(coda: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${coda}/habilitar`, {});
  }
}
