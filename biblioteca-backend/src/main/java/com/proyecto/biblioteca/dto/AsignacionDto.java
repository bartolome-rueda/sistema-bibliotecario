package com.proyecto.biblioteca.dto;

/**
 * DTOs de B-17, B-18 y B-19 (pantallas de doble lista).
 * Los nombres de los campos coinciden con asignacion.model.ts del frontend.
 */
public final class AsignacionDto {

    private AsignacionDto() {
    }

    /** Elemento de la lista izquierda: el Menú / Rol / Usuario que se elige (radio). */
    public record Padre(String id, String nombre, String detalle) {
    }

    /** Elemento de la lista derecha: el Proceso / Menú / Rol que se marca (check). */
    public record Hijo(Integer id, String nombre, String detalle, boolean asignado) {
    }
}
