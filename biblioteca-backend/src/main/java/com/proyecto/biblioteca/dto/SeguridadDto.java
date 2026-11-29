package com.proyecto.biblioteca.dto;

/**
 * DTOs de B-15 (Gestión Roles) y B-16 (Gestión Menús).
 * Los nombres de los campos coinciden con seguridad.model.ts del frontend.
 */
public final class SeguridadDto {

    private SeguridadDto() {
    }

    public record RolGestion(Integer codr, String nombre, Integer estado) {
    }

    public record MenuGestion(Integer codm, String nombre, Integer estado) {
    }

    /** Cuerpo de POST y PUT: solo el nombre. */
    public record NombreRequest(String nombre) {
    }
}
