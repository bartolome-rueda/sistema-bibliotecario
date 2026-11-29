package com.proyecto.biblioteca.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;


@Component
public class GuardiaAcceso {

    static final String PROCESO_RECUPERACION = "/asignar-roles-usuario";

    private final JdbcTemplate jdbc;

    public GuardiaAcceso(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public String loginConectado() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a == null ? null : a.getName();
    }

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
