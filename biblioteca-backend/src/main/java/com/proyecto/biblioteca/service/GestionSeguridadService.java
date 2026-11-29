package com.proyecto.biblioteca.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.dto.SeguridadDto.MenuGestion;
import com.proyecto.biblioteca.dto.SeguridadDto.RolGestion;


@Service
public class GestionSeguridadService {

    private static final int MAX_NOMBRE = 40;

    private final JdbcTemplate jdbc;
    private final GuardiaAcceso guardia;

    public GestionSeguridadService(JdbcTemplate jdbc, GuardiaAcceso guardia) {
        this.jdbc = jdbc;
        this.guardia = guardia;
    }

    private static final RowMapper<RolGestion> ROL = (rs, n) ->
            new RolGestion(rs.getInt("CODR"), rs.getString("NOMBRE"), rs.getInt("ESTADO"));

    private static final RowMapper<MenuGestion> MENU = (rs, n) ->
            new MenuGestion(rs.getInt("CODM"), rs.getString("NOMBRE"), rs.getInt("ESTADO"));

    // ------------------------------------------------------------
    // B-15 : ROLES
    // ------------------------------------------------------------

    public List<RolGestion> listarRoles(String filtro, String estado) {
        return listar("ROLES", "CODR", filtro, estado, ROL);
    }

    @Transactional
    public RolGestion registrarRol(String nombre) {
        int codr = registrar("ROLES", "CODR", nombre, "rol");
        return obtener("ROLES", "CODR", codr, ROL);
    }

    @Transactional
    public RolGestion modificarRol(int codr, String nombre) {
        modificar("ROLES", "CODR", codr, nombre, "rol");
        return obtener("ROLES", "CODR", codr, ROL);
    }

    @Transactional
    public void eliminarRol(int codr) {
        guardia.protegerPropioAcceso(() -> cambiarEstado("ROLES", "CODR", codr, 0, "rol"));
    }

    @Transactional
    public void habilitarRol(int codr) {
        cambiarEstado("ROLES", "CODR", codr, 1, "rol");
    }

    // ------------------------------------------------------------
    // B-16 : MENUS
    // ------------------------------------------------------------

    public List<MenuGestion> listarMenus(String filtro, String estado) {
        return listar("MENUS", "CODM", filtro, estado, MENU);
    }

    @Transactional
    public MenuGestion registrarMenu(String nombre) {
        int codm = registrar("MENUS", "CODM", nombre, "menú");
        return obtener("MENUS", "CODM", codm, MENU);
    }

    @Transactional
    public MenuGestion modificarMenu(int codm, String nombre) {
        modificar("MENUS", "CODM", codm, nombre, "menú");
        return obtener("MENUS", "CODM", codm, MENU);
    }

    @Transactional
    public void eliminarMenu(int codm) {
        guardia.protegerPropioAcceso(() -> cambiarEstado("MENUS", "CODM", codm, 0, "menú"));
    }

    @Transactional
    public void habilitarMenu(int codm) {
        cambiarEstado("MENUS", "CODM", codm, 1, "menú");
    }

    // ------------------------------------------------------------
    // Lógica común
    // ------------------------------------------------------------

    private <T> List<T> listar(String tabla, String id, String filtro, String estado, RowMapper<T> mapper) {

        StringBuilder sql = new StringBuilder(
                "SELECT " + id + ", NOMBRE, ESTADO FROM " + tabla + " WHERE 1 = 1");
        List<Object> args = new ArrayList<>();

        if (filtro != null && !filtro.isBlank()) {
            sql.append(" AND NOMBRE ILIKE ?");
            args.add("%" + filtro.trim() + "%");
        }
        if ("activos".equals(estado)) {
            sql.append(" AND ESTADO = 1");
        } else if ("bajas".equals(estado)) {
            sql.append(" AND ESTADO = 0");
        }
        sql.append(" ORDER BY NOMBRE");

        return jdbc.query(sql.toString(), mapper, args.toArray());
    }

    private <T> T obtener(String tabla, String id, int codigo, RowMapper<T> mapper) {
        List<T> r = jdbc.query(
                "SELECT " + id + ", NOMBRE, ESTADO FROM " + tabla + " WHERE " + id + " = ?",
                mapper, codigo);
        if (r.isEmpty()) {
            throw new ReglaNegocioException("El registro no existe.");
        }
        return r.get(0);
    }

    private String validarNombre(String nombre, String etiqueta) {
        if (nombre == null || nombre.isBlank()) {
            throw new ReglaNegocioException("El nombre del " + etiqueta + " es obligatorio.");
        }
        String limpio = nombre.trim();
        if (limpio.length() > MAX_NOMBRE) {
            throw new ReglaNegocioException("El nombre no puede pasar de " + MAX_NOMBRE + " caracteres.");
        }
        return limpio;
    }

    /** Evita dos filas con el mismo nombre (sin distinguir mayúsculas). */
    private void verificarRepetido(String tabla, String id, String nombre, Integer codigoActual, String etiqueta) {
        Integer repetidos;
        if (codigoActual == null) {
            repetidos = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM " + tabla + " WHERE LOWER(NOMBRE) = LOWER(?)",
                    Integer.class, nombre);
        } else {
            repetidos = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM " + tabla + " WHERE LOWER(NOMBRE) = LOWER(?) AND " + id + " <> ?",
                    Integer.class, nombre, codigoActual);
        }
        if (repetidos != null && repetidos > 0) {
            throw new ReglaNegocioException("Ya existe un " + etiqueta + " con ese nombre.");
        }
    }

    private int registrar(String tabla, String id, String nombre, String etiqueta) {
        String limpio = validarNombre(nombre, etiqueta);
        verificarRepetido(tabla, id, limpio, null, etiqueta);
        Integer codigo = jdbc.queryForObject(
                "INSERT INTO " + tabla + " (NOMBRE, ESTADO) VALUES (?, 1) RETURNING " + id,
                Integer.class, limpio);
        return codigo;
    }

    private void modificar(String tabla, String id, int codigo, String nombre, String etiqueta) {
        String limpio = validarNombre(nombre, etiqueta);
        verificarRepetido(tabla, id, limpio, codigo, etiqueta);
        int filas = jdbc.update("UPDATE " + tabla + " SET NOMBRE = ? WHERE " + id + " = ?", limpio, codigo);
        if (filas == 0) {
            throw new ReglaNegocioException("El " + etiqueta + " no existe.");
        }
    }

    private void cambiarEstado(String tabla, String id, int codigo, int nuevoEstado, String etiqueta) {
        int filas = jdbc.update(
                "UPDATE " + tabla + " SET ESTADO = ? WHERE " + id + " = ? AND ESTADO <> ?",
                nuevoEstado, codigo, nuevoEstado);
        if (filas == 0) {
            throw new ReglaNegocioException(nuevoEstado == 0
                    ? "El " + etiqueta + " no existe o ya está dado de baja."
                    : "El " + etiqueta + " no existe o ya está activo.");
        }
    }
}
