package com.proyecto.biblioteca.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.dto.CirculacionDto.DetalleDevolucion;
import com.proyecto.biblioteca.dto.CirculacionDto.DetallePrestamo;
import com.proyecto.biblioteca.dto.CirculacionDto.Devolucion;
import com.proyecto.biblioteca.dto.CirculacionDto.DevolucionRequest;
import com.proyecto.biblioteca.dto.CirculacionDto.EjemplarLibre;
import com.proyecto.biblioteca.dto.CirculacionDto.Estudiante;
import com.proyecto.biblioteca.dto.CirculacionDto.Prestamo;
import com.proyecto.biblioteca.dto.CirculacionDto.PrestamoRequest;

/**
 * B-12, B-13 y B-14.
 *
 * Disponibilidad de EJEMPLARES: 1 = libre, 0 = ocupado.
 *   - Registrar préstamo      -> ejemplares pasan a 0
 *   - Registrar devolución    -> ejemplares pasan a 1
 *   - Anular devolución       -> ejemplares vuelven a 0
 *   - Eliminar préstamo       -> libera los ejemplares que seguían prestados
 *
 * DPRESTAMO.ESTADO: 1 = prestado, 0 = devuelto.
 */
@Service
public class CirculacionService {

    private static final String NOMBRE_ESTUDIANTE =
            "TRIM(CONCAT_WS(' ', p.NOMBRE, p.AP, p.AM))";

    private final JdbcTemplate jdbc;

    public CirculacionService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private final RowMapper<Prestamo> prestamoMapper = (rs, n) -> new Prestamo(
            rs.getInt("CODP"),
            rs.getDate("FECHA").toLocalDate(),
            rs.getString("ESTUDIANTE"),
            rs.getDate("FINI").toLocalDate(),
            rs.getDate("FFIN").toLocalDate(),
            rs.getInt("TIPOPRES"),
            rs.getInt("ESTADO"));

    private final RowMapper<Devolucion> devolucionMapper = (rs, n) -> new Devolucion(
            rs.getInt("CODD"),
            rs.getDate("FECHA").toLocalDate(),
            rs.getString("ESTUDIANTE"),
            rs.getInt("ESTADO"));

    private static final String SELECT_PRESTAMO =
            "SELECT m.CODP, m.FECHA, " + NOMBRE_ESTUDIANTE + " AS ESTUDIANTE, "
            + "m.FINI, m.FFIN, m.TIPOPRES, m.ESTADO "
            + "FROM MPRESTAMO m "
            + "JOIN DATOS d ON d.CI = m.CI "
            + "JOIN PERSONAS p ON p.CODPER = d.CODPER ";

    // ------------------------------------------------------------
    // Utilidades
    // ------------------------------------------------------------

    private String loginActual() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            throw new CirculacionException("No hay un usuario conectado.");
        }
        return auth.getName();
    }

    /** Agrega el filtro de estado (activos / bajas / todos) sobre la columna dada. */
    private void filtroEstado(StringBuilder sql, String columna, String estado) {
        if ("activos".equals(estado)) {
            sql.append(" AND ").append(columna).append(" = 1");
        } else if ("bajas".equals(estado)) {
            sql.append(" AND ").append(columna).append(" = 0");
        }
    }

    private void filtroFechas(StringBuilder sql, List<Object> args, String columna,
                              LocalDate inicio, LocalDate fin) {
        if (inicio != null) {
            sql.append(" AND ").append(columna).append(" >= ?");
            args.add(java.sql.Date.valueOf(inicio));
        }
        if (fin != null) {
            sql.append(" AND ").append(columna).append(" <= ?");
            args.add(java.sql.Date.valueOf(fin));
        }
    }

    private void filtroEstudiante(StringBuilder sql, List<Object> args, String estudiante) {
        if (estudiante != null && !estudiante.isBlank()) {
            sql.append(" AND ").append(NOMBRE_ESTUDIANTE).append(" ILIKE ?");
            args.add("%" + estudiante.trim() + "%");
        }
    }

    private Prestamo obtenerPrestamo(int codp) {
        List<Prestamo> r = jdbc.query(SELECT_PRESTAMO + "WHERE m.CODP = ?", prestamoMapper, codp);
        if (r.isEmpty()) {
            throw new CirculacionException("El préstamo no existe.");
        }
        return r.get(0);
    }

    private List<Integer> sinRepetidos(List<Integer> lista, String vacio) {
        if (lista == null || lista.isEmpty()) {
            throw new CirculacionException(vacio);
        }
        return new ArrayList<>(new java.util.LinkedHashSet<>(lista));
    }

    // ------------------------------------------------------------
    // B-12.1 : listas auxiliares
    // ------------------------------------------------------------

    public List<Estudiante> listarEstudiantes() {
        return jdbc.query(
                "SELECT d.CI, " + NOMBRE_ESTUDIANTE + " AS NOMBRE "
                + "FROM DATOS d JOIN PERSONAS p ON p.CODPER = d.CODPER "
                + "WHERE p.ESTADO = 1 AND p.TIPOPER = 'P' ORDER BY NOMBRE",
                (rs, n) -> new Estudiante(rs.getInt("CI"), rs.getString("NOMBRE")));
    }

    public List<EjemplarLibre> listarEjemplaresLibres() {
        return jdbc.query(
                "SELECT e.CODINV, t.TITULO FROM EJEMPLARES e JOIN TEXTOS t ON t.CODT = e.CODT "
                + "WHERE e.DISPONIBLE = 1 AND e.ESTADO = 1 AND t.ESTADO = 1 "
                + "ORDER BY t.TITULO, e.CODINV",
                (rs, n) -> new EjemplarLibre(rs.getInt("CODINV"), rs.getString("TITULO")));
    }

    // ------------------------------------------------------------
    // B-12 : préstamos
    // ------------------------------------------------------------

    public List<Prestamo> listarPrestamos(LocalDate inicio, LocalDate fin,
                                          String estudiante, String estado) {
        StringBuilder sql = new StringBuilder(SELECT_PRESTAMO).append("WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        filtroFechas(sql, args, "m.FECHA", inicio, fin);
        filtroEstudiante(sql, args, estudiante);
        filtroEstado(sql, "m.ESTADO", estado);
        sql.append(" ORDER BY m.FECHA DESC, m.CODP DESC");
        return jdbc.query(sql.toString(), prestamoMapper, args.toArray());
    }

    public List<DetallePrestamo> detallePrestamo(int codp) {
        return jdbc.query(
                "SELECT dp.CODINV, t.TITULO, dp.ESTADO FROM DPRESTAMO dp "
                + "JOIN EJEMPLARES e ON e.CODINV = dp.CODINV "
                + "JOIN TEXTOS t ON t.CODT = e.CODT "
                + "WHERE dp.CODP = ? ORDER BY dp.CODINV",
                (rs, n) -> new DetallePrestamo(rs.getInt("CODINV"), rs.getString("TITULO"), rs.getInt("ESTADO")),
                codp);
    }

    @Transactional
    public Prestamo registrarPrestamo(PrestamoRequest r) {

        if (r.fecha() == null || r.fini() == null || r.ffin() == null) {
            throw new CirculacionException("Complete las fechas del préstamo.");
        }
        if (r.ffin().isBefore(r.fini())) {
            throw new CirculacionException("La fecha fin no puede ser anterior a la fecha de inicio.");
        }
        if (r.tipopres() == null || (r.tipopres() != 1 && r.tipopres() != 2)) {
            throw new CirculacionException("Tipo de préstamo inválido.");
        }
        if (r.ci() == null) {
            throw new CirculacionException("Seleccione el estudiante.");
        }
        // CORRECCION 2: el prestatario debe existir, estar activo y ser estudiante/publico (TIPOPER = 'P'),
        // los mismos criterios con que se arma la lista de estudiantes (B-12.1).
        Integer existe = jdbc.queryForObject(
                "SELECT COUNT(*) FROM DATOS d JOIN PERSONAS p ON p.CODPER = d.CODPER "
              + "WHERE d.CI = ? AND p.ESTADO = 1 AND p.TIPOPER = 'P'",
                Integer.class, r.ci());
        if (existe == null || existe == 0) {
            throw new CirculacionException("El estudiante no existe o no está habilitado.");
        }

        List<Integer> ejemplares = sinRepetidos(r.ejemplares(), "Seleccione al menos un ejemplar.");

        // Bloquea cada ejemplar y verifica que siga LIBRE.
        for (Integer codinv : ejemplares) {
            List<Integer> disp = jdbc.query(
                    "SELECT DISPONIBLE FROM EJEMPLARES WHERE CODINV = ? AND ESTADO = 1 FOR UPDATE",
                    (rs, n) -> rs.getInt(1), codinv);
            if (disp.isEmpty()) {
                throw new CirculacionException("El ejemplar " + codinv + " no existe o está dado de baja.");
            }
            if (disp.get(0) != 1) {
                throw new CirculacionException("El ejemplar " + codinv + " ya no está libre.");
            }
        }

        Integer codp = jdbc.queryForObject(
                "INSERT INTO MPRESTAMO (FECHA, FINI, FFIN, TIPOPRES, ESTADO, CI, LOGIN) "
                + "VALUES (?, ?, ?, ?, 1, ?, ?) RETURNING CODP",
                Integer.class,
                java.sql.Date.valueOf(r.fecha()), java.sql.Date.valueOf(r.fini()),
                java.sql.Date.valueOf(r.ffin()), r.tipopres(), r.ci(), loginActual());

        for (Integer codinv : ejemplares) {
            jdbc.update("INSERT INTO DPRESTAMO (CODP, CODINV, ESTADO) VALUES (?, ?, 1)", codp, codinv);
            jdbc.update("UPDATE EJEMPLARES SET DISPONIBLE = 0 WHERE CODINV = ?", codinv);
        }

        return obtenerPrestamo(codp);
    }

    /** B-12.2 : baja lógica; libera los ejemplares que seguían prestados. */
    @Transactional
    public void eliminarPrestamo(int codp) {

        Prestamo p = obtenerPrestamo(codp);
        if (p.estado() != 1) {
            throw new CirculacionException("El préstamo ya está dado de baja.");
        }

        jdbc.update("UPDATE EJEMPLARES SET DISPONIBLE = 1 WHERE CODINV IN "
                + "(SELECT CODINV FROM DPRESTAMO WHERE CODP = ? AND ESTADO = 1)", codp);
        jdbc.update("UPDATE MPRESTAMO SET ESTADO = 0 WHERE CODP = ?", codp);
    }

    // ------------------------------------------------------------
    // B-13 : devoluciones
    // ------------------------------------------------------------

    /**
     * estado = "prestados": préstamos activos con algún ejemplar pendiente.
     * estado = "devueltos": préstamos activos con todos los ejemplares devueltos.
     */
    public List<Prestamo> listarPrestamosParaDevolucion(LocalDate inicio, LocalDate fin,
                                                        String estudiante, String codinv,
                                                        String estado) {
        StringBuilder sql = new StringBuilder(SELECT_PRESTAMO).append("WHERE m.ESTADO = 1");
        List<Object> args = new ArrayList<>();
        filtroFechas(sql, args, "m.FECHA", inicio, fin);
        filtroEstudiante(sql, args, estudiante);

        if ("devueltos".equals(estado)) {
            sql.append(" AND NOT EXISTS (SELECT 1 FROM DPRESTAMO x WHERE x.CODP = m.CODP AND x.ESTADO = 1)");
        } else {
            sql.append(" AND EXISTS (SELECT 1 FROM DPRESTAMO x WHERE x.CODP = m.CODP AND x.ESTADO = 1)");
        }

        if (codinv != null && !codinv.isBlank()) {
            try {
                args.add(Integer.parseInt(codinv.trim()));
            } catch (NumberFormatException e) {
                throw new CirculacionException("El número de inventario debe ser numérico.");
            }
            sql.append(" AND EXISTS (SELECT 1 FROM DPRESTAMO y WHERE y.CODP = m.CODP AND y.CODINV = ?)");
        }

        sql.append(" ORDER BY m.FECHA DESC, m.CODP DESC");
        return jdbc.query(sql.toString(), prestamoMapper, args.toArray());
    }

    @Transactional
    public Devolucion registrarDevolucion(DevolucionRequest r) {

        if (r.codp() == null) {
            throw new CirculacionException("Seleccione un préstamo.");
        }
        List<Integer> ejemplares = sinRepetidos(r.ejemplares(), "Marque al menos un ejemplar para devolver.");

        Prestamo p = obtenerPrestamo(r.codp());
        if (p.estado() != 1) {
            throw new CirculacionException("El préstamo está dado de baja.");
        }

        // Cada ejemplar debe pertenecer al préstamo y seguir prestado.
        Set<Integer> pendientes = new HashSet<>(jdbc.query(
                "SELECT CODINV FROM DPRESTAMO WHERE CODP = ? AND ESTADO = 1 FOR UPDATE",
                (rs, n) -> rs.getInt(1), r.codp()));
        for (Integer codinv : ejemplares) {
            if (!pendientes.contains(codinv)) {
                throw new CirculacionException("El ejemplar " + codinv + " no está pendiente de devolución en este préstamo.");
            }
        }

        Integer codd = jdbc.queryForObject(
                "INSERT INTO MDEVOL (FECHA, ESTADO, LOGIN, CODP) VALUES (CURRENT_DATE, 1, ?, ?) RETURNING CODD",
                Integer.class, loginActual(), r.codp());

        for (Integer codinv : ejemplares) {
            jdbc.update("INSERT INTO DDEVOL (CODD, CODINV) VALUES (?, ?)", codd, codinv);
            jdbc.update("UPDATE DPRESTAMO SET ESTADO = 0 WHERE CODP = ? AND CODINV = ?", r.codp(), codinv);
            jdbc.update("UPDATE EJEMPLARES SET DISPONIBLE = 1 WHERE CODINV = ?", codinv);
        }

        return obtenerDevolucion(codd);
    }

    // ------------------------------------------------------------
    // B-14 : anulación de devoluciones
    // ------------------------------------------------------------

    private static final String SELECT_DEVOLUCION =
            "SELECT md.CODD, md.FECHA, " + NOMBRE_ESTUDIANTE + " AS ESTUDIANTE, md.ESTADO "
            + "FROM MDEVOL md "
            + "JOIN MPRESTAMO m ON m.CODP = md.CODP "
            + "JOIN DATOS d ON d.CI = m.CI "
            + "JOIN PERSONAS p ON p.CODPER = d.CODPER ";

    private Devolucion obtenerDevolucion(int codd) {
        List<Devolucion> r = jdbc.query(SELECT_DEVOLUCION + "WHERE md.CODD = ?", devolucionMapper, codd);
        if (r.isEmpty()) {
            throw new CirculacionException("La devolución no existe.");
        }
        return r.get(0);
    }

    public List<Devolucion> listarDevoluciones(LocalDate inicio, LocalDate fin,
                                               String estudiante, String estado) {
        StringBuilder sql = new StringBuilder(SELECT_DEVOLUCION).append("WHERE 1 = 1");
        List<Object> args = new ArrayList<>();
        filtroFechas(sql, args, "md.FECHA", inicio, fin);
        filtroEstudiante(sql, args, estudiante);
        filtroEstado(sql, "md.ESTADO", estado);
        sql.append(" ORDER BY md.FECHA DESC, md.CODD DESC");
        return jdbc.query(sql.toString(), devolucionMapper, args.toArray());
    }

    public List<DetalleDevolucion> detalleDevolucion(int codd) {
        return jdbc.query(
                "SELECT dd.CODINV, t.TITULO FROM DDEVOL dd "
                + "JOIN EJEMPLARES e ON e.CODINV = dd.CODINV "
                + "JOIN TEXTOS t ON t.CODT = e.CODT "
                + "WHERE dd.CODD = ? ORDER BY dd.CODINV",
                (rs, n) -> new DetalleDevolucion(rs.getInt("CODINV"), rs.getString("TITULO")),
                codd);
    }

    /** Anula la devolución y vuelve a dejar los ejemplares como prestados. */
    @Transactional
    public void anularDevolucion(int codd) {

        Devolucion d = obtenerDevolucion(codd);
        if (d.estado() != 1) {
            throw new CirculacionException("La devolución ya está anulada.");
        }

        Integer codp = jdbc.queryForObject("SELECT CODP FROM MDEVOL WHERE CODD = ?", Integer.class, codd);
        Prestamo p = obtenerPrestamo(codp);
        if (p.estado() != 1) {
            // El préstamo ya fue dado de baja: sus ejemplares no deben volver a
            // "prestado". Solo se marca la devolución como anulada.
            jdbc.update("UPDATE MDEVOL SET ESTADO = 0 WHERE CODD = ?", codd);
            return;
        }

        List<Integer> ejemplares = jdbc.query(
                "SELECT CODINV FROM DDEVOL WHERE CODD = ?", (rs, n) -> rs.getInt(1), codd);

        // Si el ejemplar ya fue prestado a otra persona no se puede revertir.
        for (Integer codinv : ejemplares) {
            List<Integer> disp = jdbc.query(
                    "SELECT DISPONIBLE FROM EJEMPLARES WHERE CODINV = ? FOR UPDATE",
                    (rs, n) -> rs.getInt(1), codinv);
            if (disp.isEmpty() || disp.get(0) != 1) {
                throw new CirculacionException("No se puede anular: el ejemplar " + codinv
                        + " ya fue prestado nuevamente.");
            }
        }

        for (Integer codinv : ejemplares) {
            jdbc.update("UPDATE DPRESTAMO SET ESTADO = 1 WHERE CODP = ? AND CODINV = ?", codp, codinv);
            jdbc.update("UPDATE EJEMPLARES SET DISPONIBLE = 0 WHERE CODINV = ?", codinv);
        }
        jdbc.update("UPDATE MDEVOL SET ESTADO = 0 WHERE CODD = ?", codd);
    }
}
