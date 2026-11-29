export interface PersonaGestion {
  codper: number;
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: 'M' | 'F' | '';
  estado: number;

  tipoper: 'A' | 'P' | '';
  foto: string | null;
  ci: string | null;
  telefonos: string[];
  tieneAcceso: boolean;
  login: string | null;
}

export interface DatosAcceso {
  codper: number;
  login: string;
  password: string;
}
