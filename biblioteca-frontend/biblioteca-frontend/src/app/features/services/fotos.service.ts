import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface FotoResponse { foto: string; }
import { environment } from '../../../environments/environment';

const BASE_URL = environment.apiUrl;

@Injectable({ providedIn: 'root' })
export class FotosService {

  private http = inject(HttpClient);
  urlFoto(nombreArchivo: string | null | undefined): string | null {
    return nombreArchivo
      ? `${BASE_URL}/uploads/fotos/${nombreArchivo}`
      : null;
  }

  subir(codper: number, archivo: File): Observable<FotoResponse> {
    const formData = new FormData();
    formData.append('archivo', archivo);
    return this.http.post<FotoResponse>(
      `${BASE_URL}/personas/${codper}/foto`,
      formData
    );
  }
}