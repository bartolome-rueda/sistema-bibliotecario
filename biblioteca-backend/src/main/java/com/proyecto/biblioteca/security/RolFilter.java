package com.proyecto.biblioteca.security;

import java.io.IOException;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Autorización por rol en el backend.
 * Corre después de JwtFilter. Verifica en cada petición que:
 *  1. el usuario siga activo y su persona también (si no: 401), y
 *  2. alguno de sus roles activos tenga un menú con el proceso que habilita la ruta (si no: 403).
 * Se crea con "new" en SecurityConfig (no es @Component) para que corra una sola vez, dentro de la cadena de seguridad.
 */
public class RolFilter extends OncePerRequestFilter {

    private static final String SQL_USUARIO_ACTIVO =
            "SELECT u.CODPER FROM USUARIOS u "
          + "JOIN PERSONAS pe ON pe.CODPER = u.CODPER AND pe.ESTADO = 1 "
          + "WHERE u.LOGIN = ? AND u.ESTADO = 1";

    private static final String SQL_PROCESOS =
            "SELECT DISTINCT p.ENLACE FROM ROLUSU ru "
          + "JOIN ROLES r    ON r.CODR = ru.CODR AND r.ESTADO = 1 "
          + "JOIN ROLME rm   ON rm.CODR = r.CODR "
          + "JOIN MENUS m    ON m.CODM = rm.CODM AND m.ESTADO = 1 "
          + "JOIN MEPRO mp   ON mp.CODM = m.CODM "
          + "JOIN PROCESOS p ON p.CODP = mp.CODP AND p.ESTADO = 1 "
          + "WHERE ru.LOGIN = ?";

    private final JdbcTemplate jdbc;

    public RolFilter(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        // Sin token válido: lo resuelve el entry point (401)
        if (auth == null || !auth.isAuthenticated() || "OPTIONS".equals(request.getMethod())) {
            filterChain.doFilter(request, response);
            return;
        }

        String ruta = request.getRequestURI().substring(request.getContextPath().length());
        if (ruta.length() > 1 && ruta.endsWith("/")) {
            ruta = ruta.substring(0, ruta.length() - 1);
        }

        // Rutas públicas o internas: no dependen del rol
        if (ruta.startsWith("/auth/") || ruta.startsWith("/publico/")
                || ruta.startsWith("/uploads/") || ruta.equals("/error")) {
            filterChain.doFilter(request, response);
            return;
        }

        String login = auth.getName();

        // 1. Usuario y persona activos
        List<Integer> codpers = jdbc.query(SQL_USUARIO_ACTIVO,
                (rs, n) -> rs.getInt(1), login);
        if (codpers.isEmpty()) {
            RespuestaSeguridad.escribir(response, 401,
                    "Sesión no válida: el usuario o la persona están dados de baja.");
            return;
        }

        // 2. Proceso requerido por la ruta
        List<String> requeridos = PermisosRuta.requeridos(request.getMethod(), ruta);
        if (requeridos == null) {
            RespuestaSeguridad.escribir(response, 403, "Ruta no autorizada.");
            return;
        }
        if (requeridos == PermisosRuta.LIBRE) {
            filterChain.doFilter(request, response);
            return;
        }

        // Su propia persona (GET /personas/{codper})
        if (requeridos == PermisosRuta.PROPIA
                && ruta.equals("/personas/" + codpers.get(0))) {
            filterChain.doFilter(request, response);
            return;
        }

        List<String> misProcesos = jdbc.query(SQL_PROCESOS, (rs, n) -> rs.getString(1), login);
        boolean permitido = requeridos.stream().anyMatch(misProcesos::contains);

        if (!permitido) {
            RespuestaSeguridad.escribir(response, 403,
                    "No tiene permiso para esta operación.");
            return;
        }

        filterChain.doFilter(request, response);
    }
}
