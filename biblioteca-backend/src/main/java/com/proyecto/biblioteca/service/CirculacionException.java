package com.proyecto.biblioteca.service;

/** Error de regla de negocio en Circulación (se responde 400 con {mensaje}). */
public class CirculacionException extends RuntimeException {

    private static final long serialVersionUID = 1L;

	public CirculacionException(String mensaje) {
        super(mensaje);
    }
}
