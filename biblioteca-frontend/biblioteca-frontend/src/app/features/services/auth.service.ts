import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, finalize, map, shareReplay, tap } from 'rxjs';

import { LoginRequest, LoginResponse } from '../model/auth.model';
import { environment } from '../../../environments/environment';
import { RolesService } from './roles.service';
import { NotificacionesService } from '../../shared/services/notificaciones.service';


@Injectable({providedIn: 'root'})
export class AuthService {

  private apiUrl = environment.apiUrl;
  private http = inject(HttpClient);
  private router = inject(Router);
  private rolesService = inject(RolesService);
  private notificaciones = inject(NotificacionesService);

  readonly avisoVencimiento = signal(false);
  private temporizadorAviso: ReturnType<typeof setTimeout> | undefined;
  private temporizadorVence: ReturnType<typeof setTimeout> | undefined;
  private renovando$: Observable<void> | null = null;
  private usuarioActualSignal = signal<string | null>(null);
  usuarioActual = this.usuarioActualSignal.asReadonly();
  private nombreUsuarioSignal = signal<string | null>(null);
  nombreUsuario =this.nombreUsuarioSignal.asReadonly();

  private fotoUsuarioSignal =
    signal<string | null>(null);
  fotoUsuario = this.fotoUsuarioSignal.asReadonly();

  constructor() {
    this.restaurarSesion();
  }

  private restaurarSesion(): void {
    const token = sessionStorage.getItem('token');
    const login = sessionStorage.getItem('login');

    if (!token || !login || this.tokenVencido(token)) {
      this.borrarSesionGuardada();
      return;
    }

    this.programarAvisos();
    this.usuarioActualSignal.set(login);
    this.nombreUsuarioSignal.set(sessionStorage.getItem('nombre'));

    const codper = this.obtenerCodper();
    if (codper !== null) {
      queueMicrotask(() => {
        this.http.get<{ foto: string | null }>(`${this.apiUrl}/personas/${codper}`).subscribe({
          next: (persona) => this.fotoUsuarioSignal.set(persona.foto),
          error: () => this.fotoUsuarioSignal.set(null)
        });
      });
    }
  }
  
  private datosToken(token: string): { exp: number; iat: number } | null {
    try {
      const carga = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      const datos = JSON.parse(atob(carga));
      if (typeof datos.exp !== 'number') { return null; }
      const exp = datos.exp * 1000;
      const iat = typeof datos.iat === 'number' ? datos.iat * 1000 : exp - 60 * 60 * 1000;
      return { exp, iat };
    } catch {
      return null;
    }
  }

  private tokenVencido(token: string): boolean {
    const datos = this.datosToken(token);
    return !datos || datos.exp <= Date.now();
  }
  debeRenovar(): boolean {
    const token = sessionStorage.getItem('token');
    const datos = token ? this.datosToken(token) : null;
    if (!datos) { return false; }

    const restante = datos.exp - Date.now();
    const vida = datos.exp - datos.iat;
    const umbral = Math.min(10 * 60 * 1000, vida / 2);

    return restante > 0 && restante < umbral;
  }

  renovarToken(): Observable<void> {

    if (!this.renovando$) {
      this.renovando$ = this.http.post<{ token: string }>(`${this.apiUrl}/auth/renovar`, {}).pipe(
        tap(r => {
          sessionStorage.setItem('token', r.token);
          this.programarAvisos();
        }),
        map(() => undefined),
        finalize(() => { this.renovando$ = null; }),
        shareReplay(1)
      );
    }

    return this.renovando$;
  }

  /** Acción del botón "Aceptar" del aviso de vencimiento. */
  renovarDesdeAviso(): void {
    this.renovarToken().subscribe({
      next: () => this.notificaciones.mostrar('Sesión renovada.', 'exito'),
      error: () => { /* el interceptor ya trata el 401 */ }
    });
  }

  cerrarAviso(): void {
    this.avisoVencimiento.set(false);
  }

  private programarAvisos(): void {
    this.cancelarTemporizadores();
    const token = sessionStorage.getItem('token');
    const datos = token ? this.datosToken(token) : null;
    if (!datos) { return; }

    const restante = datos.exp - Date.now();
    if (restante <= 0) { return; }

    const antes = Math.min(5 * 60 * 1000, (datos.exp - datos.iat) / 4);

    if (restante > antes) {
      this.temporizadorAviso = setTimeout(() => this.avisoVencimiento.set(true), restante - antes);
    } else {
      this.avisoVencimiento.set(true);
    }

    this.temporizadorVence = setTimeout(() => this.expirarSesion(), restante);
  }

  private cancelarTemporizadores(): void {
    clearTimeout(this.temporizadorAviso);
    clearTimeout(this.temporizadorVence);
    this.avisoVencimiento.set(false);
  }

  private expirarSesion(): void {
    const token = sessionStorage.getItem('token');
    if (!token || !this.tokenVencido(token)) { return; }

    this.logout();
    this.rolesService.limpiar();
    this.notificaciones.mostrar('Su sesión venció. Inicie sesión nuevamente.', 'error');
    this.router.navigateByUrl('/');
  }

  private borrarSesionGuardada(): void {
    ['token', 'login', 'codper', 'nombre', 'rol'].forEach(k => sessionStorage.removeItem(k));
  }


  login(
    request: LoginRequest
  ): Observable<LoginResponse> {

    return this.http.post<LoginResponse>(
      `${this.apiUrl}/auth/login`,
      request
    ).pipe(

      tap(respuesta => {

        sessionStorage.setItem(
          'token',
          respuesta.token
        );

        sessionStorage.setItem(
          'login',
          respuesta.login
        );

        sessionStorage.setItem(
          'codper',
          respuesta.codper.toString()
        );

        sessionStorage.setItem('nombre', respuesta.user);
        this.programarAvisos();
        this.usuarioActualSignal.set(
          respuesta.login
        );

        this.nombreUsuarioSignal.set(
          respuesta.user
        );

        this.http.get<{ foto: string | null }>(
          `${this.apiUrl}/personas/${respuesta.codper}`
        ).subscribe({
          next: (persona) => this.fotoUsuarioSignal.set(persona.foto),
          error: () => this.fotoUsuarioSignal.set(null)
        });
      })
    );
  }

  actualizarFotoUsuario(foto: string | null): void {
    this.fotoUsuarioSignal.set(foto);
  }
  obtenerToken(): string | null {

    return sessionStorage.getItem('token');
  }
  obtenerLogin(): string | null {
    return sessionStorage.getItem('login');
  }
  obtenerCodper(): number | null {

    const codper =
      sessionStorage.getItem('codper');

    return codper
      ? Number(codper)
      : null;
  }

  estaAutenticado(): boolean {
    return this.obtenerToken() !== null;
  }

  logout(): void {

    this.borrarSesionGuardada();
    this.cancelarTemporizadores();
    this.usuarioActualSignal.set(null);
    this.nombreUsuarioSignal.set(null);
    this.fotoUsuarioSignal.set(null);
  }
}
