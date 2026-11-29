package com.proyecto.biblioteca.util;

/**
 * M1. Parte un filtro escrito por el usuario en palabras (p. ej. "Gabriel García" -> ["Gabriel", "García"]).
 * Cada palabra debe aparecer en el nombre completo; por eso se pasan a la consulta como N parámetros
 * (los que sobran quedan vacíos, y un LIKE '%%' siempre acepta).
 * Si hay más palabras que parámetros, las últimas se unen en la última (siguen buscándose juntas).
 */
public final class FiltroPalabras {

    private FiltroPalabras() {
    }

    public static String[] de(String filtro, int cantidad) {

        String[] resultado = new String[cantidad];
        java.util.Arrays.fill(resultado, "");

        if (filtro == null || filtro.isBlank()) {
            return resultado;
        }

        String[] palabras = filtro.trim().split("\\s+", cantidad);
        for (int i = 0; i < palabras.length; i++) {
            resultado[i] = escapar(palabras[i]);
        }
        return resultado;
    }
    /** Los comodines % y _ del usuario se buscan como texto literal. */
    private static String escapar(String p) {
        return p.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
