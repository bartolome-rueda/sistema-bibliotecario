export interface TextoAutor {
  coda: number;
  nombreAutor?: string;
}

export interface Texto {
  codt: number;
  titulo: string;
  resumen: string | null;
  isbn: string | null;
  edicion: number | null;
  fechaPub: string | null;
  coda: number;
  code: number;
  nombreArea?: string;
  nombreEditorial?: string;
  tipoTexto: 'I' | 'D';
  codtipo: number | null;
  documento: string | null;
  estado: number;
  autores: TextoAutor[];
}
