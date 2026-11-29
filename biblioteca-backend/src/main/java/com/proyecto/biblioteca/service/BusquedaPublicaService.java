package com.proyecto.biblioteca.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.proyecto.biblioteca.dto.BusquedaPublicaDto.Ejemplar;
import com.proyecto.biblioteca.dto.BusquedaPublicaDto.Opcion;
import com.proyecto.biblioteca.dto.BusquedaPublicaDto.Pagina;

/**
 * B-20 y B-20.1. Busqueda publica (sin login) de ejemplares digitales.
 * Un ejemplar digital es un TEXTO activo cuyo TIPO tiene SW = 1 y que
 * tiene documento cargado en TIPOTEX.DOCUM.
 */
@Service
public class BusquedaPublicaService {

    public static final int POR_PAGINA = 10;

    private static final String AUTORES_SQL =
            "(SELECT STRING_AGG(CONCAT_WS(' ', au.NOMBRE, au.AP, au.AM), ', ' ORDER BY au.NOMBRE, au.AP) "
          + "   FROM ESCRIBEN es JOIN AUTORES au ON au.CODA = es.CODA "
          + "  WHERE es.CODT = t.CODT)";

    private static final String FROM_SQL =
            " FROM TEXTOS t "
          + " JOIN AREAS a       ON a.CODA = t.CODA "
          + " JOIN EDITORIALES e ON e.CODE = t.CODE "
          + " JOIN TIPOTEX tt    ON tt.CODT = t.CODT "
          + " JOIN TIPOS ti      ON ti.CODTIPO = tt.CODTIPO "
          + " WHERE t.ESTADO = 1 AND ti.ESTADO = 1 AND ti.SW = 1 "
          + "   AND tt.DOCUM IS NOT NULL AND tt.DOCUM <> '' ";

    private static final String SELECT_SQL =
            "SELECT t.CODT, ti.CODTIPO, t.TITULO, COALESCE(" + AUTORES_SQL + ", '') AS AUTORES, "
          + "       e.NOMBRE AS EDITORIAL, TO_CHAR(t.FECHAPUB, 'DD/MM/YYYY') AS FECHA, "
          + "       a.NOMBRE AS AREA, ti.NOMBRE AS TIPO, tt.DOCUM ";

    private final JdbcTemplate jdbc;

    public BusquedaPublicaService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    private static Ejemplar mapear(java.sql.ResultSet rs, int n) throws java.sql.SQLException {
        return new Ejemplar(
                rs.getInt("CODT"), rs.getInt("CODTIPO"), rs.getString("TITULO"),
                rs.getString("AUTORES"), rs.getString("EDITORIAL"), rs.getString("FECHA"),
                rs.getString("AREA"), rs.getString("TIPO"), rs.getString("DOCUM"));
    }

    private static boolean hay(String s) {
        return s != null && !s.isBlank();
    }

    /** Todos los parametros son opcionales. */
    public Pagina buscar(String titulo, String autor, Integer coda, Integer code,
                         Integer codtipo, int pagina) {

        StringBuilder where = new StringBuilder();
        List<Object> params = new ArrayList<>();

        if (hay(titulo)) {
            where.append(" AND LOWER(t.TITULO) LIKE ? ");
            params.add("%" + titulo.trim().toLowerCase() + "%");
        }
        if (hay(autor)) {
            where.append(" AND EXISTS (SELECT 1 FROM ESCRIBEN es JOIN AUTORES au ON au.CODA = es.CODA "
                       + " WHERE es.CODT = t.CODT "
                       + " AND LOWER(CONCAT_WS(' ', au.NOMBRE, au.AP, au.AM)) LIKE ?) ");
            params.add("%" + autor.trim().toLowerCase() + "%");
        }
        if (coda != null)    { where.append(" AND t.CODA = ? ");      params.add(coda); }
        if (code != null)    { where.append(" AND t.CODE = ? ");      params.add(code); }
        if (codtipo != null) { where.append(" AND ti.CODTIPO = ? ");  params.add(codtipo); }

        Long total = jdbc.queryForObject(
                "SELECT COUNT(*)" + FROM_SQL + where, Long.class, params.toArray());
        long cantidad = total == null ? 0 : total;

        int totalPaginas = (int) Math.max(1, Math.ceil(cantidad / (double) POR_PAGINA));
        int pag = Math.min(Math.max(pagina, 1), totalPaginas);

        List<Object> paramsPagina = new ArrayList<>(params);
        paramsPagina.add(POR_PAGINA);
        paramsPagina.add((pag - 1) * POR_PAGINA);

        List<Ejemplar> filas = jdbc.query(
                SELECT_SQL + FROM_SQL + where
              + " ORDER BY t.TITULO, t.CODT, ti.CODTIPO LIMIT ? OFFSET ? ",
                BusquedaPublicaService::mapear, paramsPagina.toArray());

        return new Pagina(cantidad, totalPaginas, pag, filas);
    }

    /** B-20.1: un ejemplar digital concreto. */
    public Optional<Ejemplar> obtener(int codt, int codtipo) {
        List<Ejemplar> r = jdbc.query(
                SELECT_SQL + FROM_SQL + " AND t.CODT = ? AND ti.CODTIPO = ? ",
                BusquedaPublicaService::mapear, codt, codtipo);
        return r.stream().findFirst();
    }

    public List<Opcion> areas() {
        return jdbc.query("SELECT CODA, NOMBRE FROM AREAS WHERE ESTADO = 1 ORDER BY NOMBRE",
                (rs, _) -> new Opcion(rs.getInt(1), rs.getString(2)));
    }

    public List<Opcion> editoriales() {
        return jdbc.query("SELECT CODE, NOMBRE FROM EDITORIALES WHERE ESTADO = 1 ORDER BY NOMBRE",
                (rs, _) -> new Opcion(rs.getInt(1), rs.getString(2)));
    }

    /** Solo los tipos que llevan documento digital (SW = 1). */
    public List<Opcion> tiposDigitales() {
        return jdbc.query("SELECT CODTIPO, NOMBRE FROM TIPOS WHERE ESTADO = 1 AND SW = 1 ORDER BY NOMBRE",
                (rs, _) -> new Opcion(rs.getInt(1), rs.getString(2)));
    }
}
