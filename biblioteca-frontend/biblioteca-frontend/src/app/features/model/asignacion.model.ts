export interface Padre {
  id: string; 
  nombre: string;
  detalle?: string | null;
}

export interface Hijo {
  id: number;
  nombre: string;
  detalle?: string | null;
  asignado: boolean;
}

export type ModoAsignacion = 'si' | 'no' | 'todos';
