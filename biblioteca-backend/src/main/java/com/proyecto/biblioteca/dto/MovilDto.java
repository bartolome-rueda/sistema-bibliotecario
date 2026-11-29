package com.proyecto.biblioteca.dto;

import java.util.List;

/** Respuestas de la app movil (solo lectura). Las fechas viajan en formato ISO (yyyy-MM-dd). */
public class MovilDto {

    private MovilDto() {
    }

    /** Un prestamo en la lista. */
    public record PrestamoResumen(
            Integer codp,
            String fecha,
            String fini,
            String ffin,
            Integer tipopres,
            String tipo,            // "Domicilio" o "Sala"
            String estado,          // PENDIENTE, VENCIDO, ENTREGADO, ANULADO
            int totalLibros,
            int pendientes,
            String primerTitulo,
            Integer diasRestantes   // dias hasta ffin (negativo = vencido); null si no esta pendiente
    ) {
    }

    /** Un libro dentro del prestamo. */
    public record LibroPrestamo(
            Integer codinv,
            String titulo,
            String autores,
            boolean devuelto,
            String fechaDevolucion  // null si aun no se devolvio
    ) {
    }
    /** Perfil del usuario conectado: nombre completo y nombre del archivo de su foto (PERSONAS.FOTO). */
    public record Perfil(
            String nombre,
            String foto             // null si no tiene foto
    ) {
    }

    /** Detalle de un prestamo. */
    public record PrestamoDetalle(
            Integer codp,
            String fecha,
            String fini,
            String ffin,
            Integer tipopres,
            String tipo,
            String estado,
            int totalLibros,
            int pendientes,
            Integer diasRestantes,
            String bibliotecario,   // quien registro el prestamo
            List<LibroPrestamo> libros
    ) {
    }
}
