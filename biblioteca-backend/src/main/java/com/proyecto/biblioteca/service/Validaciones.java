package com.proyecto.biblioteca.service;

import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * Validaciones comunes (M2 y M3). Todas lanzan IllegalArgumentException con un mensaje legible;
 * ManejoErrores lo convierte en 400 {"mensaje": "..."}.
 */
@Component
public class Validaciones {

    private final JdbcTemplate jdbc;

    public Validaciones(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    // ---------- Texto ----------

    /** Texto obligatorio: sin espacios sobrantes y con la longitud máxima de la columna. */
    public static String obligatorio(String valor, String etiqueta, int max) {
        String limpio = valor == null ? "" : valor.trim().replaceAll("\\s+", " ");
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El campo «" + etiqueta + "» es obligatorio.");
        }
        return largo(limpio, etiqueta, max);
    }

    /** Texto opcional: devuelve null si viene vacío. */
    public static String opcional(String valor, String etiqueta, int max) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        return largo(valor.trim().replaceAll("\\s+", " "), etiqueta, max);
    }

    private static String largo(String valor, String etiqueta, int max) {
        if (valor.length() > max) {
            throw new IllegalArgumentException(
                    "«" + etiqueta + "» no puede pasar de " + max + " caracteres.");
        }
        return valor;
    }

    // ---------- Valores cerrados ----------

    public static String genero(String valor, boolean obligatorio) {
        if (valor == null || valor.isBlank()) {
            if (obligatorio) {
                throw new IllegalArgumentException("Seleccione el género (F o M).");
            }
            return null;
        }
        String g = valor.trim().toUpperCase();
        if (!g.equals("F") && !g.equals("M")) {
            throw new IllegalArgumentException("El género debe ser F o M.");
        }
        return g;
    }

    public static String tipoPersona(String valor) {
        String t = valor == null ? "" : valor.trim().toUpperCase();
        if (!t.equals("A") && !t.equals("P")) {
            throw new IllegalArgumentException(
                    "El tipo de persona debe ser A (personal) o P (estudiante/público).");
        }
        return t;
    }

    // ---------- Unicidad (M3) ----------

    /**
     * Rechaza un nombre repetido en una tabla de catálogo (AREAS, EDITORIALES, TIPOS),
     * sin distinguir mayúsculas ni espacios. Si el repetido está dado de baja, lo dice.
     *
     * @param tabla     nombre de tabla (valor fijo del código, nunca del usuario)
     * @param columnaPk clave primaria de esa tabla
     * @param codActual código del registro que se está modificando (null al adicionar)
     */
    public void nombreUnico(String tabla, String columnaPk, Integer codActual,
                            String nombre, String etiqueta) {

        String sql = "SELECT ESTADO FROM " + tabla
                + " WHERE LOWER(TRIM(NOMBRE)) = LOWER(?)"
                + (codActual != null ? " AND " + columnaPk + " <> ?" : "");

        List<Integer> estados = codActual != null
                ? jdbc.queryForList(sql, Integer.class, nombre, codActual)
                : jdbc.queryForList(sql, Integer.class, nombre);

        avisarSiExiste(estados, etiqueta);
    }

    /** Un autor se considera repetido si coinciden nombre, apellido paterno y materno. */
    public void autorUnico(Integer codActual, String nombre, String ap, String am) {

        String sql = "SELECT ESTADO FROM AUTORES WHERE LOWER(TRIM(NOMBRE)) = LOWER(?)"
                + " AND LOWER(COALESCE(TRIM(AP), '')) = LOWER(?)"
                + " AND LOWER(COALESCE(TRIM(AM), '')) = LOWER(?)"
                + (codActual != null ? " AND CODA <> ?" : "");

        String a = ap == null ? "" : ap;
        String m = am == null ? "" : am;

        List<Integer> estados = codActual != null
                ? jdbc.queryForList(sql, Integer.class, nombre, a, m, codActual)
                : jdbc.queryForList(sql, Integer.class, nombre, a, m);

        avisarSiExiste(estados, "autor");
    }

    private void avisarSiExiste(List<Integer> estados, String etiqueta) {
        if (estados.isEmpty()) {
            return;
        }
        boolean activo = estados.stream().anyMatch(e -> e != null && e == 1);
        throw new IllegalArgumentException(activo
                ? "Ya existe un " + etiqueta + " con ese nombre."
                : "Ya existe un " + etiqueta + " con ese nombre, pero está dado de baja. "
                  + "Habilítelo desde el filtro «Bajas».");
    }
}
