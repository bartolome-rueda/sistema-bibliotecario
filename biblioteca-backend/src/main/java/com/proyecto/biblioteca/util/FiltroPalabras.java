package com.proyecto.biblioteca.util;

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
    private static String escapar(String p) {
        return p.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
