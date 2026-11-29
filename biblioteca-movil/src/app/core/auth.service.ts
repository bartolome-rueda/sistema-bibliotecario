import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

import { environment } from '../../environments/environment';

export interface LoginResponse {
  mensaje: string;
  user: string;
  login: string;
  cedula: number | null;
  codper: number;
  fecha: string;
  token: string;
}

const K_TOKEN = 'bib_token';
const K_NOMBRE = 'bib_nombre';
const K_LOGIN = 'bib_login';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);

  avisoLogin: string | null = null;

  login(login: string, passwd: string): Observable<LoginResponse> {
    return this.http
      .post<LoginResponse>(`${environment.apiUrl}/auth/login`, { login, passwd })
      .pipe(tap((r) => this.guardar(r)));
  }

  get token(): string | null {
    return this.leer(K_TOKEN);
  }
  get nombre(): string {
    return this.leer(K_NOMBRE) ?? '';
  }
  get haySesion(): boolean {
    return !!this.token;
  }

  cerrarSesion(): void {
    this.borrar();
    this.router.navigateByUrl('/login', { replaceUrl: true });
  }

  cerrarPorExpiracion(): void {
    this.avisoLogin = 'Tu sesión venció. Ingresa de nuevo.';
    this.cerrarSesion();
  }

  private guardar(r: LoginResponse): void {
    try {
      localStorage.setItem(K_TOKEN, r.token);
      localStorage.setItem(K_NOMBRE, r.user ?? r.login);
      localStorage.setItem(K_LOGIN, r.login);
    } catch { /* sin almacenamiento: la sesion dura mientras la app este abierta */ }
  }
  private leer(k: string): string | null {
    try { return localStorage.getItem(k); } catch { return null; }
  }
  private borrar(): void {
    try {
      localStorage.removeItem(K_TOKEN);
      localStorage.removeItem(K_NOMBRE);
      localStorage.removeItem(K_LOGIN);
    } catch { /* nada */ }
  }
}
