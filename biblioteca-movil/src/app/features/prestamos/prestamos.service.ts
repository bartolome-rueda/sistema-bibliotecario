import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { environment } from '../../../environments/environment';
import { Prestamo, PrestamoDetalle } from './prestamos.model';

export interface Perfil {
  nombre: string;
  foto: string | null;
}

@Injectable({ providedIn: 'root' })
export class PrestamosService {
  private http = inject(HttpClient);
  private url = `${environment.apiUrl}/movil/prestamos`;

  perfil(): Observable<Perfil> {
    return this.http.get<Perfil>(`${environment.apiUrl}/movil/perfil`);
  }

  listar(): Observable<Prestamo[]> {
    return this.http.get<Prestamo[]>(this.url);
  }

  detalle(codp: number): Observable<PrestamoDetalle> {
    return this.http.get<PrestamoDetalle>(`${this.url}/${codp}`);
  }
}
