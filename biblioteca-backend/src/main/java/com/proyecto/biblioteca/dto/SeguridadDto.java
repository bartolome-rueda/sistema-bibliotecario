package com.proyecto.biblioteca.dto;


public final class SeguridadDto {

    private SeguridadDto() {
    }

    public record RolGestion(Integer codr, String nombre, Integer estado) {
    }

    public record MenuGestion(Integer codm, String nombre, Integer estado) {
    }

    public record NombreRequest(String nombre) {
    }
}
