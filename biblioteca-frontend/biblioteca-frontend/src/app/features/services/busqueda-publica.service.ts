import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import {
  EjemplarDigital,
  FiltrosBusqueda,
  OpcionCombo,
  PaginaEjemplares
} from '../model/busqueda-publica.model';

@Injectable({ providedIn: 'root' })
export class BusquedaPublicaService {

  private apiUrl = `${environment.apiUrl}/publico`;

  private http = inject(HttpClient);

  buscar(f: FiltrosBusqueda): Observable<PaginaEjemplares> {
    let params = new HttpParams().set('pagina', f.pagina ?? 1);
    if (f.titulo?.trim()) params = params.set('titulo', f.titulo.trim());
    if (f.autor?.trim()) params = params.set('autor', f.autor.trim());
    if (f.coda) params = params.set('coda', f.coda);
    if (f.code) params = params.set('code', f.code);
    if (f.codtipo) params = params.set('codtipo', f.codtipo);
    return this.http.get<PaginaEjemplares>(`${this.apiUrl}/ejemplares-digitales`, { params });
  }

  obtener(codt: number, codtipo: number): Observable<EjemplarDigital> {
    return this.http.get<EjemplarDigital>(`${this.apiUrl}/ejemplares-digitales/${codt}/${codtipo}`);
  }

  areas(): Observable<OpcionCombo[]> {
    return this.http.get<OpcionCombo[]>(`${this.apiUrl}/areas`);
  }

  editoriales(): Observable<OpcionCombo[]> {
    return this.http.get<OpcionCombo[]>(`${this.apiUrl}/editoriales`);
  }

  tipos(): Observable<OpcionCombo[]> {
    return this.http.get<OpcionCombo[]>(`${this.apiUrl}/tipos`);
  }

  urlDocumento(nombre: string): string {
    return `${environment.apiUrl}/uploads/documentos/${encodeURIComponent(nombre)}`;
  }
}
