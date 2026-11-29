package com.proyecto.biblioteca.dto;

import java.util.List;

/** B-4: una página de personas más el total, para que el paginador sepa cuántas páginas hay. */
public record PaginaPersonasResponse(
        List<PersonaGestionResponse> contenido,
        int totalPaginas,
        long total) {
}
