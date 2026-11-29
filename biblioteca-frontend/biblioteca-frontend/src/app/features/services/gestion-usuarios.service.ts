import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { PersonaGestion, DatosAcceso } from '../model/persona-gestion.model';
import { PersonaDetalle } from '../model/persona-detalle.model';
import { environment } from '../../../environments/environment';

export interface FiltroUsuarios {
  filtro?: string;
  tipoper?: 'A' | 'P' | '';
  estado: 'activos' | 'bajas' | 'todos';
  pagina: number;
}

export interface PaginaUsuarios {
  contenido: PersonaGestion[];
  totalPaginas: number;
  total: number;
}

@Injectable({ providedIn: 'root' })
export class GestionUsuariosService {

  private apiUrl = `${environment.apiUrl}/gestion-usuarios`;
  private http = inject(HttpClient);

  listar(f: FiltroUsuarios): Observable<PaginaUsuarios> {

    const params: Record<string, string> = {
      estado: f.estado,
      pagina: String(f.pagina)
    };

    if (f.filtro) { params['filtro'] = f.filtro; }
    if (f.tipoper) { params['tipoper'] = f.tipoper; }
    return this.http.get<PaginaUsuarios>(this.apiUrl, { params });
  }

  registrar(persona: Partial<PersonaGestion>): Observable<PersonaGestion> {
    return this.http.post<PersonaGestion>(this.apiUrl, persona);
  }

  modificar(codper: number, persona: Partial<PersonaGestion>): Observable<PersonaGestion> {
    return this.http.put<PersonaGestion>(`${this.apiUrl}/${codper}`, persona);
  }

  eliminar(codper: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codper}/eliminar`, {});
  }

  habilitar(codper: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codper}/habilitar`, {});
  }

  asignarAcceso(datos: DatosAcceso): Observable<void> {
    return this.http.post<void>(
      `${this.apiUrl}/${datos.codper}/acceso`,
      { login: datos.login, password: datos.password }
    );
  }
  modificarAcceso(codper: number, password: string): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${codper}/acceso`, { password });
  }
  obtenerDetalle(codper: number): Observable<PersonaDetalle> {
  return this.http.get<PersonaDetalle>(
    `${environment.apiUrl}/personas/${codper}/detalle`
  );
}
}
