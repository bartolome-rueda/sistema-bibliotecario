import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Editorial } from '../model/editorial.model';
import { environment } from '../../../environments/environment';

@Injectable({ providedIn: 'root' })
export class EditorialesService {

  private apiUrl = `${environment.apiUrl}/editoriales`;
  private http = inject(HttpClient);

  listar(estado: 'activos' | 'bajas' | 'todos'): Observable<Editorial[]> {
    return this.http.get<Editorial[]>(this.apiUrl, { params: { estado } });
  }

  buscar(filtro: string, estado: 'activos' | 'bajas' | 'todos'): Observable<Editorial[]> {
    return this.http.get<Editorial[]>(`${this.apiUrl}/buscar`, { params: { filtro, estado } });
  }

  registrar(editorial: Partial<Editorial>): Observable<Editorial> {
    return this.http.post<Editorial>(this.apiUrl, editorial);
  }

  modificar(code: number, editorial: Partial<Editorial>): Observable<Editorial> {
    return this.http.put<Editorial>(`${this.apiUrl}/${code}`, editorial);
  }

  eliminar(code: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${code}/eliminar`, {});
  }

  habilitar(code: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${code}/habilitar`, {});
  }
}
