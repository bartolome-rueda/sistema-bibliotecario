package com.proyecto.biblioteca.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.dto.AsignacionDto.Hijo;
import com.proyecto.biblioteca.dto.AsignacionDto.Padre;

/**
 * B-17. ASIGNAR PROCESOS A UN MENU  (tipo "procesos-menu")  -> tabla MEPRO  (CODM, CODP)
 * B-18. ASIGNAR MENUS A UN ROL      (tipo "menus-rol")      -> tabla ROLME  (CODR, CODM)
 * B-19. ASIGNAR ROLES A UN USUARIO  (tipo "roles-usuario")  -> tabla ROLUSU (CODR, LOGIN)
 *
 * "Padre" = lo que se elige con el radio (Menú / Rol / Usuario).
 * "Hijo"  = lo que se marca con el check (Proceso / Menú / Rol).
 *
 * Las tablas de asignación no tienen ESTADO, por eso quitar una asignación
 * es un DELETE real de esa fila (no de los datos del menú, rol o usuario).
 * Solo se listan padres e hijos activos (ESTADO = 1).
 */
@Service
public class AsignacionesService {

    /**
     * Todas las sentencias reciben los parámetros en el orden (padre, hijo).
     * Los textos SQL son constantes del servicio; nada del usuario se concatena.
     */
    private record Config(
            boolean padreTexto,
            String padreExiste,
            String hijoExiste,
            String padresSql,
            String hijosSql,
            String insertSql,
            String deleteSql) {
    }

    private static final Map<String, Config> CONFIG = Map.of(

        "procesos-menu", new Config(
            false,
            "SELECT COUNT(*) FROM MENUS WHERE CODM = ? AND ESTADO = 1",
            "SELECT COUNT(*) FROM PROCESOS WHERE CODP = ? AND ESTADO = 1",
            "SELECT CAST(m.CODM AS VARCHAR) AS ID, m.NOMBRE AS NOMBRE, CAST(NULL AS VARCHAR) AS DETALLE "
                + "FROM MENUS m WHERE m.ESTADO = 1 AND m.NOMBRE ILIKE ? ORDER BY m.NOMBRE",
            "SELECT h.CODP AS ID, h.NOMBRE AS NOMBRE, h.ENLACE AS DETALLE, "
                + "EXISTS (SELECT 1 FROM MEPRO r WHERE r.CODM = ? AND r.CODP = h.CODP) AS ASIGNADO "
                + "FROM PROCESOS h WHERE h.ESTADO = 1 AND (h.NOMBRE ILIKE ? OR h.ENLACE ILIKE ?) "
                + "ORDER BY h.NOMBRE",
            "INSERT INTO MEPRO (CODM, CODP) SELECT ?, ? "
                + "WHERE NOT EXISTS (SELECT 1 FROM MEPRO WHERE CODM = ? AND CODP = ?)",
            "DELETE FROM MEPRO WHERE CODM = ? AND CODP = ?"),

        "menus-rol", new Config(
            false,
            "SELECT COUNT(*) FROM ROLES WHERE CODR = ? AND ESTADO = 1",
            "SELECT COUNT(*) FROM MENUS WHERE CODM = ? AND ESTADO = 1",
            "SELECT CAST(r.CODR AS VARCHAR) AS ID, r.NOMBRE AS NOMBRE, CAST(NULL AS VARCHAR) AS DETALLE "
                + "FROM ROLES r WHERE r.ESTADO = 1 AND r.NOMBRE ILIKE ? ORDER BY r.NOMBRE",
            "SELECT h.CODM AS ID, h.NOMBRE AS NOMBRE, CAST(NULL AS VARCHAR) AS DETALLE, "
                + "EXISTS (SELECT 1 FROM ROLME r WHERE r.CODR = ? AND r.CODM = h.CODM) AS ASIGNADO "
                + "FROM MENUS h WHERE h.ESTADO = 1 AND h.NOMBRE ILIKE ? ORDER BY h.NOMBRE",
            "INSERT INTO ROLME (CODR, CODM) SELECT ?, ? "
                + "WHERE NOT EXISTS (SELECT 1 FROM ROLME WHERE CODR = ? AND CODM = ?)",
            "DELETE FROM ROLME WHERE CODR = ? AND CODM = ?"),

        "roles-usuario", new Config(
            true,
            "SELECT COUNT(*) FROM USUARIOS WHERE LOGIN = ? AND ESTADO = 1",
            "SELECT COUNT(*) FROM ROLES WHERE CODR = ? AND ESTADO = 1",
            "SELECT u.LOGIN AS ID, "
                + "TRIM(p.NOMBRE || ' ' || COALESCE(p.AP, '') || ' ' || COALESCE(p.AM, '')) AS NOMBRE, "
                + "u.LOGIN AS DETALLE "
                + "FROM USUARIOS u JOIN PERSONAS p ON p.CODPER = u.CODPER "
                + "WHERE u.ESTADO = 1 "
                + "AND (TRIM(p.NOMBRE || ' ' || COALESCE(p.AP, '') || ' ' || COALESCE(p.AM, '')) ILIKE ? "
                + "OR u.LOGIN ILIKE ?) "
                + "ORDER BY NOMBRE",
            "SELECT h.CODR AS ID, h.NOMBRE AS NOMBRE, CAST(NULL AS VARCHAR) AS DETALLE, "
                + "EXISTS (SELECT 1 FROM ROLUSU r WHERE r.LOGIN = ? AND r.CODR = h.CODR) AS ASIGNADO "
                + "FROM ROLES h WHERE h.ESTADO = 1 AND h.NOMBRE ILIKE ? ORDER BY h.NOMBRE",
            "INSERT INTO ROLUSU (LOGIN, CODR) SELECT ?, ? "
                + "WHERE NOT EXISTS (SELECT 1 FROM ROLUSU WHERE LOGIN = ? AND CODR = ?)",
            "DELETE FROM ROLUSU WHERE LOGIN = ? AND CODR = ?")
    );

    private final JdbcTemplate jdbc;
    private final GuardiaAcceso guardia;

    public AsignacionesService(JdbcTemplate jdbc, GuardiaAcceso guardia) {
        this.jdbc = jdbc;
        this.guardia = guardia;
    }

    private Config config(String tipo) {
        Config c = CONFIG.get(tipo);
        if (c == null) {
            throw new ReglaNegocioException("Tipo de asignación desconocido: " + tipo);
        }
        return c;
    }

    /** El padre llega como texto en la URL; los códigos numéricos se convierten a Integer. */
    private Object padreParam(Config c, String padre) {
        if (c.padreTexto()) {
            return padre;
        }
        try {
            return Integer.valueOf(padre);
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException("Código inválido: " + padre);
        }
    }

    private static int contarParametros(String sql) {
        return sql.length() - sql.replace("?", "").length();
    }

    private static String patron(String filtro) {
        return "%" + (filtro == null ? "" : filtro.trim()) + "%";
    }

    // ------------------------------------------------------------
    // Lista izquierda (radio)
    // ------------------------------------------------------------

    public List<Padre> listarPadres(String tipo, String filtro) {
        Config c = config(tipo);
        List<Object> args = new ArrayList<>();
        for (int i = 0; i < contarParametros(c.padresSql()); i++) {
            args.add(patron(filtro));
        }
        return jdbc.query(c.padresSql(),
                (rs, _) -> new Padre(rs.getString("ID"), rs.getString("NOMBRE"), rs.getString("DETALLE")),
                args.toArray());
    }

    // ------------------------------------------------------------
    // Lista derecha (check): modo = si | no | todos
    // ------------------------------------------------------------

    public List<Hijo> listarHijos(String tipo, String padre, String filtro, String modo) {
        Config c = config(tipo);

        List<Object> args = new ArrayList<>();
        args.add(padreParam(c, padre));
        for (int i = 1; i < contarParametros(c.hijosSql()); i++) {
            args.add(patron(filtro));
        }

        List<Hijo> todos = jdbc.query(c.hijosSql(),
                (rs, _) -> new Hijo(rs.getInt("ID"), rs.getString("NOMBRE"),
                        rs.getString("DETALLE"), rs.getBoolean("ASIGNADO")),
                args.toArray());

        if ("si".equals(modo)) {
            return todos.stream().filter(Hijo::asignado).toList();
        }
        if ("no".equals(modo)) {
            return todos.stream().filter(h -> !h.asignado()).toList();
        }
        return todos;
    }

    // ------------------------------------------------------------
    // Marcar / desmarcar (se guarda al instante)
    // ------------------------------------------------------------

    @Transactional
    public void asignar(String tipo, String padre, int hijo) {
        Config c = config(tipo);
        Object p = padreParam(c, padre);
        verificarExistencia(c, p, hijo);
        jdbc.update(c.insertSql(), p, hijo, p, hijo);
    }

    @Transactional
    public void quitar(String tipo, String padre, int hijo) {
        Config c = config(tipo);
        Object p = padreParam(c, padre);
        // Candado: no quitarse a uno mismo el acceso a B-19
        guardia.protegerPropioAcceso(() -> jdbc.update(c.deleteSql(), p, hijo));
    }

    private void verificarExistencia(Config c, Object padre, int hijo) {
        Integer padres = jdbc.queryForObject(c.padreExiste(), Integer.class, padre);
        if (padres == null || padres == 0) {
            throw new ReglaNegocioException("El elemento seleccionado no existe o está dado de baja.");
        }
        Integer hijos = jdbc.queryForObject(c.hijoExiste(), Integer.class, hijo);
        if (hijos == null || hijos == 0) {
            throw new ReglaNegocioException("El elemento a asignar no existe o está dado de baja.");
        }
    }
}
