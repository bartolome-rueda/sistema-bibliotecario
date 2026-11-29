package com.proyecto.biblioteca.dto;

public final class AsignacionDto {

    private AsignacionDto() {
    }

    public record Padre(String id, String nombre, String detalle) {
    }

    public record Hijo(Integer id, String nombre, String detalle, boolean asignado) {
    }
}
