package com.proyecto.biblioteca.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Candado contra el "auto-bloqueo": evita que el usuario conectado, con una sola acción,
 * se quite a sí mismo la capacidad de administrar roles y quede sin forma de recuperarla.
 *
 * El proceso protegido es "Asignar Roles a Usuario" (B-19): quien lo conserva siempre puede
 * volver a asignarse lo que le falte.
 */
@Component
public class GuardiaAcceso {

    static final String PROCESO_RECUPERACION = "/asignar-roles-usuario";

    private final JdbcTemplate jdbc;

    public GuardiaAcceso(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Login del usuario conectado (o null si no hay). */
    public String loginConectado() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a == null ? null : a.getName();
    }

    /**
     * Ejecuta la acción; si el usuario conectado tenía acceso a B-19 antes y deja de tenerlo
     * después, lanza error (y, al estar dentro de @Transactional, se deshace el cambio).
     */
    public void protegerPropioAcceso(Runnable accion) {
        String login = loginConectado();
        boolean teniaAcceso = login != null && tieneProceso(login, PROCESO_RECUPERACION);

        accion.run();

        if (teniaAcceso && !tieneProceso(login, PROCESO_RECUPERACION)) {
            throw new ReglaNegocioException(
                    "Esta acción le quitaría a usted mismo el acceso a Asignar Roles a Usuario "
                  + "y no podría recuperarlo. Pídale a otro administrador que la realice.");
        }
    }

    private boolean tieneProceso(String login, String enlace) {
        Integer n = jdbc.queryForObject(
                "SELECT COUNT(*) FROM ROLUSU ru "
              + "JOIN ROLES r    ON r.CODR = ru.CODR AND r.ESTADO = 1 "
              + "JOIN ROLME rm   ON rm.CODR = r.CODR "
              + "JOIN MENUS m    ON m.CODM = rm.CODM AND m.ESTADO = 1 "
              + "JOIN MEPRO mp   ON mp.CODM = m.CODM "
              + "JOIN PROCESOS p ON p.CODP = mp.CODP AND p.ESTADO = 1 "
              + "WHERE ru.LOGIN = ? AND p.ENLACE = ?",
                Integer.class, login, enlace);
        return n != null && n > 0;
    }
}
