export interface PersonaDetalle {
  codper: number;
  nombre: string;
  ap: string | null;
  am: string | null;
  genero: 'M' | 'F' | '';
  estado: number;
  tipoper: 'A' | 'P' | '';
  foto: string | null;
  ci: number | null;
  telefonos: string[];

  tieneAcceso: boolean;
  login: string | null;
  estadoUsuario: number | null;
}
