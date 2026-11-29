package com.proyecto.biblioteca.service;

/** Error de regla de negocio (se responde 400 con {mensaje}). */
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

	public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
