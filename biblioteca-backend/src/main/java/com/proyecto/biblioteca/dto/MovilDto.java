package com.proyecto.biblioteca.dto;

import java.util.List;

public class MovilDto {

    private MovilDto() {
    }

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

    public record LibroPrestamo(
            Integer codinv,
            String titulo,
            String autores,
            boolean devuelto,
            String fechaDevolucion  
    ) {
    }
    public record Perfil(
            String nombre,
            String foto          
    ) {
    }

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
