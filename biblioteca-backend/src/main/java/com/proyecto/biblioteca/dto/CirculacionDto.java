package com.proyecto.biblioteca.dto;

import java.time.LocalDate;
import java.util.List;

/**
 * DTOs de Circulación (B-12, B-13, B-14).
 * Los nombres de los campos coinciden con circulacion.model.ts del frontend.
 */
public final class CirculacionDto {

    private CirculacionDto() {
    }

    public record Estudiante(Integer ci, String nombreCompleto) {
    }

    public record EjemplarLibre(Integer codinv, String titulo) {
    }

    public record Prestamo(Integer codp, LocalDate fecha, String estudiante,
                           LocalDate fini, LocalDate ffin, Integer tipopres, Integer estado) {
    }

    public record DetallePrestamo(Integer codinv, String titulo, Integer estado) {
    }

    public record PrestamoRequest(LocalDate fecha, LocalDate fini, LocalDate ffin,
                                  Integer tipopres, Integer ci, List<Integer> ejemplares) {
    }

    public record Devolucion(Integer codd, LocalDate fecha, String estudiante, Integer estado) {
    }

    public record DetalleDevolucion(Integer codinv, String titulo) {
    }

    public record DevolucionRequest(Integer codp, List<Integer> ejemplares) {
    }
}
