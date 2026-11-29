import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Texto } from '../model/texto.model';
import { environment } from '../../../environments/environment';

export interface FiltroTextos {
  filtro?: string;
  coda?: number | null;
  code?: number | null;
  codtipo?: number | null;
  estado: 'activos' | 'bajas' | 'todos';
}

@Injectable({ providedIn: 'root' })
export class TextosService {

  private apiUrl = `${environment.apiUrl}/textos`;
  private http = inject(HttpClient);

  listar(f: FiltroTextos): Observable<Texto[]> {

    const params: Record<string, string> = { estado: f.estado };

    if (f.filtro) { params['filtro'] = f.filtro; }
    if (f.coda) { params['coda'] = String(f.coda); }
    if (f.code) { params['code'] = String(f.code); }
    if (f.codtipo) { params['codtipo'] = String(f.codtipo); }

    return this.http.get<Texto[]>(this.apiUrl, { params });
  }

  registrar(texto: Partial<Texto>): Observable<Texto> {
    return this.http.post<Texto>(this.apiUrl, texto);
  }

  modificar(codt: number, texto: Partial<Texto>): Observable<Texto> {
    return this.http.put<Texto>(`${this.apiUrl}/${codt}`, texto);
  }

  eliminar(codt: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codt}/eliminar`, {});
  }

  habilitar(codt: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codt}/habilitar`, {});
  }

  subirDocumento(codt: number, codtipo: number, archivo: File): Observable<{ documento: string }> {
    const formData = new FormData();
    formData.append('codtipo', String(codtipo));
    formData.append('archivo', archivo);
    return this.http.post<{ documento: string }>(`${this.apiUrl}/${codt}/documento`, formData);
  }
}
