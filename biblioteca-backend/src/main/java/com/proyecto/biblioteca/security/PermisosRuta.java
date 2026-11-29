package com.proyecto.biblioteca.security;

import java.util.List;


final class PermisosRuta {

    /** Cualquier usuario autenticado y activo. */
    static final List<String> LIBRE = List.of();
    /** Cualquier usuario activo para su propia persona; los demás necesitan el proceso de usuarios. */
    static final List<String> PROPIA = List.of("/gestion-usuarios", "*PROPIA*");

    private static final String AREAS = "/gestion-areas";
    private static final String EDITORIALES = "/gestion-editoriales";
    private static final String TIPOS = "/gestion-tipos";
    private static final String AUTORES = "/gestion-autores";
    private static final String TEXTOS = "/gestion-textos";
    private static final String EJEMPLARES = "/gestion-ejemplares";
    private static final String USUARIOS = "/gestion-usuarios";
    private static final String PRESTAMOS = "/gestion-prestamos";
    private static final String DEVOLUCIONES = "/gestion-devoluciones";
    private static final String ANULACION = "/anulacion-devoluciones";

    private PermisosRuta() {
    }

    /** @return procesos requeridos (cualquiera de ellos), LIBRE, o null si la ruta no tiene regla. */
    static List<String> requeridos(String metodo, String ruta) {

        boolean lectura = "GET".equals(metodo);

        // --- Circulación ---
        if (ruta.equals("/ejemplares/libres") || ruta.equals("/estudiantes")) {
            return List.of(PRESTAMOS);
        }
        if (esRuta(ruta, "/prestamos")) {
            return lectura ? List.of(PRESTAMOS, DEVOLUCIONES, ANULACION) : List.of(PRESTAMOS);
        }
        if (esRuta(ruta, "/devoluciones")) {
            if ("PUT".equals(metodo) && ruta.endsWith("/anular")) {
                return List.of(ANULACION);
            }
            if (!lectura || ruta.equals("/devoluciones/prestamos")) {
                return List.of(DEVOLUCIONES);
            }
            return List.of(DEVOLUCIONES, ANULACION);
        }

        // --- Textos y ejemplares ---
        if (esRuta(ruta, "/ejemplares")) {
            return List.of(EJEMPLARES);
        }
        if (esRuta(ruta, "/textos")) {
            return lectura ? List.of(TEXTOS, EJEMPLARES) : List.of(TEXTOS);
        }

        // --- Catálogo (la lectura sirve de combo en Textos y Ejemplares) ---
        if (esRuta(ruta, "/areas")) {
            return lectura ? List.of(AREAS, TEXTOS, EJEMPLARES) : List.of(AREAS);
        }
        if (esRuta(ruta, "/editoriales")) {
            return lectura ? List.of(EDITORIALES, TEXTOS, EJEMPLARES) : List.of(EDITORIALES);
        }
        if (esRuta(ruta, "/tipos")) {
            return lectura ? List.of(TIPOS, TEXTOS, EJEMPLARES) : List.of(TIPOS);
        }
        if (esRuta(ruta, "/autores")) {
            return lectura ? List.of(AUTORES, TEXTOS, EJEMPLARES) : List.of(AUTORES);
        }

        // --- Usuarios ---
        if (esRuta(ruta, "/gestion-usuarios")) {
            return List.of(USUARIOS);
        }
        if (esRuta(ruta, "/personas")) {
            // GET /personas/{codper}: la propia persona (cabecera/foto) o el proceso de usuarios
            if (lectura && ruta.matches("/personas/\\d+")) {
                return PROPIA;
            }
            return List.of(USUARIOS);
        }

        // --- Seguridad ---
        if (esRuta(ruta, "/gestion-roles")) {
            return List.of("/gestion-roles");
        }
        if (esRuta(ruta, "/gestion-menus")) {
            return List.of("/gestion-menus");
        }
        if (esRuta(ruta, "/asignaciones/procesos-menu")) {
            return List.of("/asignar-procesos-menu");
        }
        if (esRuta(ruta, "/asignaciones/menus-rol")) {
            return List.of("/asignar-menus-rol");
        }
        if (esRuta(ruta, "/asignaciones/roles-usuario")) {
            return List.of("/asignar-roles-usuario");
        }

        // /roles/**: RolesController ya valida que sea el propio usuario
        if (esRuta(ruta, "/roles")) {
            return LIBRE;
        }
        // --- App movil: cualquier usuario activo ve SUS prestamos (se filtra por el token) ---
        if (esRuta(ruta, "/movil")) {
            return LIBRE;
        }

        return null;
    }

    private static boolean esRuta(String ruta, String base) {
        return ruta.equals(base) || ruta.startsWith(base + "/");
    }
}
