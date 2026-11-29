package com.proyecto.biblioteca.dto;

import java.util.List;

/** B-20 / B-20.1: DTOs de la busqueda publica de ejemplares digitales. */
public class BusquedaPublicaDto {

    private BusquedaPublicaDto() {}

    /** Elemento de un combo (Area, Editorial o Tipo). */
    public record Opcion(Integer id, String nombre) {}

    /** Un ejemplar digital: un texto con su documento en un tipo. */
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

    /** Pagina de resultados con el total encontrado. */
    public record Pagina(
            long total,
            int totalPaginas,
            int pagina,
            List<Ejemplar> contenido) {}
}
