package com.proyecto.biblioteca.dto;

import java.util.List;

public class BusquedaPublicaDto {

    private BusquedaPublicaDto() {}

    public record Opcion(Integer id, String nombre) {}
    public record Ejemplar(
            Integer codt,
            Integer codtipo,
            String titulo,
            String autores,
            String editorial,
            String fecha,
            String area,
            String tipo,
            String documento) {}
    public record Pagina(
            long total,
            int totalPaginas,
            int pagina,
            List<Ejemplar> contenido) {}
}
