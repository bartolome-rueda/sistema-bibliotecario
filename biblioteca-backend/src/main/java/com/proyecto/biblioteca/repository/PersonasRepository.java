package com.proyecto.biblioteca.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.Persona;
import com.proyecto.biblioteca.util.FiltroPalabras;

public interface PersonasRepository extends JpaRepository<Persona, Integer> {

    /** M1: cada palabra del filtro debe aparecer en "nombre + ap + am". */
    @Query("""
        SELECT p
        FROM Persona p
        WHERE
            LOWER(CONCAT(p.nombre, ' ', COALESCE(p.ap, ''), ' ', COALESCE(p.am, ''))) LIKE LOWER(CONCAT('%', :t1, '%'))
            AND LOWER(CONCAT(p.nombre, ' ', COALESCE(p.ap, ''), ' ', COALESCE(p.am, ''))) LIKE LOWER(CONCAT('%', :t2, '%'))
            AND LOWER(CONCAT(p.nombre, ' ', COALESCE(p.ap, ''), ' ', COALESCE(p.am, ''))) LIKE LOWER(CONCAT('%', :t3, '%'))
            AND LOWER(CONCAT(p.nombre, ' ', COALESCE(p.ap, ''), ' ', COALESCE(p.am, ''))) LIKE LOWER(CONCAT('%', :t4, '%'))
            AND (:estado IS NULL OR p.estado = :estado)
            AND (:tipoper IS NULL OR p.tipoper = :tipoper)
        ORDER BY p.ap, p.am, p.nombre, p.codper
        """)
    Page<Persona> buscarPorPalabras(
            @Param("t1") String t1,
            @Param("t2") String t2,
            @Param("t3") String t3,
            @Param("t4") String t4,
            @Param("estado") Integer estado,
            @Param("tipoper") String tipoper,
            Pageable pageable);

    default Page<Persona> buscar(String filtro, Integer estado, String tipoper, Pageable pageable) {
        String[] t = FiltroPalabras.de(filtro, 4);
        return buscarPorPalabras(t[0], t[1], t[2], t[3], estado, tipoper, pageable);
    }
}
