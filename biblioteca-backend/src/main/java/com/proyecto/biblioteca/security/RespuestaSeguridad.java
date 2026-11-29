package com.proyecto.biblioteca.security;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.http.HttpServletResponse;

/** Escribe respuestas 401/403 en JSON sin pasar por sendError (evita el redireccionamiento a /error). */
final class RespuestaSeguridad {

    private RespuestaSeguridad() {
    }

    static void escribir(HttpServletResponse response, int estado, String mensaje) throws IOException {
        response.setStatus(estado);
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write("{\"mensaje\":\"" + mensaje + "\"}");
    }
}
