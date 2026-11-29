package com.proyecto.biblioteca.service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.proyecto.biblioteca.dto.MovilDto.LibroPrestamo;
import com.proyecto.biblioteca.dto.MovilDto.PrestamoDetalle;
import com.proyecto.biblioteca.dto.MovilDto.PrestamoResumen;
import com.proyecto.biblioteca.dto.MovilDto.Perfil;

/**
 * Modulo movil: prestamos del usuario conectado.
 *
 * Relacion usada:  USUARIOS(LOGIN) -> PERSONAS(CODPER) -> DATOS(CI) -> MPRESTAMO(CI).
 * El usuario SIEMPRE sale del token (nunca de un parametro), asi nadie ve prestamos ajenos.
 *
 * Estado mostrado (se calcula aqui, no se guarda en la BD):
 *   ANULADO   : MPRESTAMO.ESTADO = 0
 *   VENCIDO   : tiene libros con DPRESTAMO.ESTADO = 1 (sin devolver) y MPRESTAMO.FFIN < hoy
 *   PENDIENTE : tiene libros con DPRESTAMO.ESTADO = 1 y FFIN >= hoy
 *   ENTREGADO : todos sus libros tienen DPRESTAMO.ESTADO = 0 (devueltos)
 */
@Service
public class MovilService {

    private final JdbcTemplate jdbc;

    public MovilService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }
    // --------------------------------------------------------------- perfil

    private static final String SQL_PERFIL = """
            SELECT TRIM(CONCAT_WS(' ', p.NOMBRE, p.AP, p.AM)) AS NOMBRE, p.FOTO
              FROM USUARIOS u
              JOIN PERSONAS p ON p.CODPER = u.CODPER
             WHERE u.LOGIN = ?
            """;

    /** Nombre completo y foto del usuario conectado (el usuario sale del token). null si no existe. */
    public Perfil perfil(String login) {
        List<Perfil> r = jdbc.query(SQL_PERFIL,
                (rs, n) -> new Perfil(rs.getString("NOMBRE"), rs.getString("FOTO")),
                login);
        return r.isEmpty() ? null : r.get(0);
    }

    // ---------------------------------------------------------------- lista

    private static final String SQL_LISTA = """
            SELECT m.CODP, m.FECHA, m.FINI, m.FFIN, m.TIPOPRES, m.ESTADO,
                   COUNT(d.CODINV)                              AS TOTAL_LIBROS,
                   COUNT(d.CODINV) FILTER (WHERE d.ESTADO = 1)  AS PENDIENTES,
                   MIN(t.TITULO)                                AS PRIMER_TITULO
              FROM USUARIOS u
              JOIN DATOS da     ON da.CODPER = u.CODPER
              JOIN MPRESTAMO m  ON m.CI = da.CI
              LEFT JOIN DPRESTAMO d  ON d.CODP = m.CODP
              LEFT JOIN EJEMPLARES e ON e.CODINV = d.CODINV
              LEFT JOIN TEXTOS t     ON t.CODT = e.CODT
             WHERE u.LOGIN = ?
             GROUP BY m.CODP
             ORDER BY m.FECHA DESC, m.CODP DESC
            """;

    public List<PrestamoResumen> listar(String login) {
        LocalDate hoy = LocalDate.now();

        return jdbc.query(SQL_LISTA, (rs, n) -> {
            LocalDate ffin = rs.getDate("FFIN").toLocalDate();
            int pendientes = rs.getInt("PENDIENTES");
            int estadoBd = rs.getInt("ESTADO");
            String estado = calcularEstado(estadoBd, pendientes, ffin, hoy);

            return new PrestamoResumen(
                    rs.getInt("CODP"),
                    iso(rs.getDate("FECHA")),
                    iso(rs.getDate("FINI")),
                    iso(ffin),
                    rs.getInt("TIPOPRES"),
                    nombreTipo(rs.getInt("TIPOPRES")),
                    estado,
                    rs.getInt("TOTAL_LIBROS"),
                    pendientes,
                    rs.getString("PRIMER_TITULO"),
                    dias(estado, ffin, hoy));
        }, login);
    }

    // -------------------------------------------------------------- detalle

    private static final String SQL_CABECERA = """
            SELECT m.CODP, m.FECHA, m.FINI, m.FFIN, m.TIPOPRES, m.ESTADO,
                   TRIM(CONCAT_WS(' ', pb.NOMBRE, pb.AP, pb.AM)) AS BIBLIOTECARIO
              FROM MPRESTAMO m
              JOIN DATOS da    ON da.CI = m.CI
              JOIN USUARIOS u  ON u.CODPER = da.CODPER AND u.LOGIN = ?
              LEFT JOIN USUARIOS ub  ON ub.LOGIN = m.LOGIN
              LEFT JOIN PERSONAS pb  ON pb.CODPER = ub.CODPER
             WHERE m.CODP = ?
            """;

    private static final String SQL_LIBROS = """
            SELECT d.CODINV, d.ESTADO, t.TITULO,
                   (SELECT STRING_AGG(TRIM(CONCAT_WS(' ', a.NOMBRE, a.AP, a.AM)), ', ' ORDER BY a.NOMBRE)
                      FROM ESCRIBEN es
                      JOIN AUTORES a ON a.CODA = es.CODA
                     WHERE es.CODT = t.CODT) AS AUTORES,
                   (SELECT MAX(md.FECHA)
                      FROM MDEVOL md
                      JOIN DDEVOL dd ON dd.CODD = md.CODD
                     WHERE md.CODP = d.CODP AND dd.CODINV = d.CODINV AND md.ESTADO = 1) AS FDEVOL
              FROM DPRESTAMO d
              JOIN EJEMPLARES e ON e.CODINV = d.CODINV
              JOIN TEXTOS t     ON t.CODT = e.CODT
             WHERE d.CODP = ?
             ORDER BY t.TITULO
            """;

    /** @return el detalle, o null si el prestamo no existe o no es del usuario conectado. */
    public PrestamoDetalle detalle(String login, Integer codp) {
        LocalDate hoy = LocalDate.now();

        List<Object[]> cab = jdbc.query(SQL_CABECERA, (rs, n) -> new Object[] {
                rs.getInt("CODP"),
                rs.getDate("FECHA"),
                rs.getDate("FINI"),
                rs.getDate("FFIN"),
                rs.getInt("TIPOPRES"),
                rs.getInt("ESTADO"),
                rs.getString("BIBLIOTECARIO")
        }, login, codp);

        if (cab.isEmpty()) {
            return null;
        }
        Object[] c = cab.get(0);

        List<LibroPrestamo> libros = jdbc.query(SQL_LIBROS, (rs, n) -> new LibroPrestamo(
                rs.getInt("CODINV"),
                rs.getString("TITULO"),
                rs.getString("AUTORES"),
                rs.getInt("ESTADO") == 0,
                iso(rs.getDate("FDEVOL"))), codp);

        int pendientes = (int) libros.stream().filter(l -> !l.devuelto()).count();
        LocalDate ffin = ((Date) c[3]).toLocalDate();
        String estado = calcularEstado((Integer) c[5], pendientes, ffin, hoy);

        return new PrestamoDetalle(
                (Integer) c[0],
                iso((Date) c[1]),
                iso((Date) c[2]),
                iso(ffin),
                (Integer) c[4],
                nombreTipo((Integer) c[4]),
                estado,
                libros.size(),
                pendientes,
                dias(estado, ffin, hoy),
                (String) c[6],
                libros);
    }

    // ------------------------------------------------------------ utilidades

    static String calcularEstado(int estadoBd, int pendientes, LocalDate ffin, LocalDate hoy) {
        if (estadoBd == 0) {
            return "ANULADO";
        }
        if (pendientes > 0) {
            return ffin.isBefore(hoy) ? "VENCIDO" : "PENDIENTE";
        }
        return "ENTREGADO";
    }

    private static Integer dias(String estado, LocalDate ffin, LocalDate hoy) {
        if ("PENDIENTE".equals(estado) || "VENCIDO".equals(estado)) {
            return (int) ChronoUnit.DAYS.between(hoy, ffin);
        }
        return null;
    }

    private static String nombreTipo(int tipopres) {
        return tipopres == 2 ? "Sala" : "Domicilio";
    }

    private static String iso(Date fecha) {
        return fecha == null ? null : fecha.toLocalDate().toString();
    }

    private static String iso(LocalDate fecha) {
        return fecha.toString();
    }
}
