export type EstadoPrestamo = 'PENDIENTE' | 'VENCIDO' | 'ENTREGADO' | 'ANULADO';

export interface Prestamo {
  codp: number;
  fecha: string;
  fini: string;
  ffin: string;
  tipopres: number;
  tipo: string;
  estado: EstadoPrestamo;
  totalLibros: number;
  pendientes: number;
  primerTitulo: string | null;
  diasRestantes: number | null;
}

export interface LibroPrestamo {
  codinv: number;
  titulo: string;
  autores: string | null;
  devuelto: boolean;
  fechaDevolucion: string | null;
}

export interface PrestamoDetalle extends Omit<Prestamo, 'primerTitulo'> {
  bibliotecario: string | null;
  libros: LibroPrestamo[];
}
