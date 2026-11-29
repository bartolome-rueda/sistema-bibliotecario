export interface OpcionCombo {
  id: number;
  nombre: string;
}

export interface EjemplarDigital {
  codt: number;
  codtipo: number;
  titulo: string;
  autores: string;
  editorial: string;
  fecha: string | null;
  area: string;
  tipo: string;
  documento: string;
}

export interface PaginaEjemplares {
  total: number;
  totalPaginas: number;
  pagina: number;
  contenido: EjemplarDigital[];
}

export interface FiltrosBusqueda {
  titulo?: string;
  autor?: string;
  coda?: number | null;
  code?: number | null;
  codtipo?: number | null;
  pagina?: number;
}
