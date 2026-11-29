export interface Estudiante {
  ci: number;
  nombreCompleto: string;
}

export interface EjemplarLibre {
  codinv: number;
  titulo: string;
}

export interface Prestamo {
  codp: number;
  fecha: string;
  estudiante: string;
  fini: string;
  ffin: string;
  tipopres: number;
  estado: number;
}

export interface DetallePrestamo {
  codinv: number;
  titulo: string;
  estado: number;
}

export interface PrestamoRequest {
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  ci: number;
  ejemplares: number[];
}

export interface Devolucion {
  codd: number;
  fecha: string;
  estudiante: string;
  estado: number;
}

export interface DetalleDevolucion {
  codinv: number;
  titulo: string;
}

export interface DevolucionRequest {
  codp: number;
  ejemplares: number[];
}

export type EstadoFiltro = 'activos' | 'bajas' | 'todos';
export type EstadoPrestamoFiltro = 'prestados' | 'devueltos';
