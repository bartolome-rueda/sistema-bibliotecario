export interface LoginRequest {
  login: string;
  passwd: string;
}
export interface LoginResponse {
  mensaje: string;
  user: string;
  login: string;
  cedula: number;
  codper: number;
  fecha: string;
  token: string;
}
