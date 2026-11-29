import { Injectable, signal } from '@angular/core';

export interface Toast {
  id: number;
  texto: string;
  tipo: 'exito' | 'error';
}

const DURACION_MS = 4000;
@Injectable({ providedIn: 'root' })
export class NotificacionesService {

  private toastsSignal = signal<Toast[]>([]);
  toasts = this.toastsSignal.asReadonly();

  private siguienteId = 0;
  mostrar(texto: string, tipo: 'exito' | 'error' = 'exito'): void {
    const id = this.siguienteId++;
    this.toastsSignal.update(lista => [...lista, { id, texto, tipo }]);
    setTimeout(() => this.cerrar(id), DURACION_MS);
  }
  cerrar(id: number): void {
    this.toastsSignal.update(lista => lista.filter(t => t.id !== id));
  }
}
