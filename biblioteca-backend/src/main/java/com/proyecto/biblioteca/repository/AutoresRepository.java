package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.Autor;
import com.proyecto.biblioteca.util.FiltroPalabras;

public interface AutoresRepository extends JpaRepository<Autor, Integer> {

    /** M1: cada palabra del filtro debe aparecer en "nombre + ap + am". */
    @Query("""
        SELECT a
        FROM Autor a
        WHERE
            LOWER(CONCAT(a.nombre, ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) LIKE LOWER(CONCAT('%', :t1, '%'))
            AND LOWER(CONCAT(a.nombre, ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) LIKE LOWER(CONCAT('%', :t2, '%'))
            AND LOWER(CONCAT(a.nombre, ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) LIKE LOWER(CONCAT('%', :t3, '%'))
            AND LOWER(CONCAT(a.nombre, ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) LIKE LOWER(CONCAT('%', :t4, '%'))
            AND (:estado IS NULL OR a.estado = :estado)
        ORDER BY a.ap, a.am, a.nombre
        """)
    List<Autor> buscarPorPalabras(
            @Param("t1") String t1,
            @Param("t2") String t2,
            @Param("t3") String t3,
            @Param("t4") String t4,
            @Param("estado") Integer estado);

    default List<Autor> buscar(String filtro, Integer estado) {
        String[] t = FiltroPalabras.de(filtro, 4);
        return buscarPorPalabras(t[0], t[1], t[2], t[3], estado);
    }
}
