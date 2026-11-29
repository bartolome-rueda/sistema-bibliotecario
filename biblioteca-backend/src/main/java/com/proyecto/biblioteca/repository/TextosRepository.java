package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.Texto;
import com.proyecto.biblioteca.util.FiltroPalabras;

public interface TextosRepository extends JpaRepository<Texto, Integer> {

    /**
     * M1: cada palabra del filtro debe aparecer en "título + nombre/apellidos de un autor",
     * de modo que "Gabriel García" encuentre los textos de ese autor.
     */
    @Query("""
        SELECT DISTINCT t
        FROM Texto t
        LEFT JOIN Escribe e ON e.id.codt = t.codt
        LEFT JOIN Autor a ON a.coda = e.id.coda
        LEFT JOIN TipoTex tt ON tt.id.codt = t.codt
        WHERE
            LOWER(CONCAT(t.titulo, ' ', COALESCE(a.nombre, ''), ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) LIKE LOWER(CONCAT('%', :t1, '%'))
            AND LOWER(CONCAT(t.titulo, ' ', COALESCE(a.nombre, ''), ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) LIKE LOWER(CONCAT('%', :t2, '%'))
            AND LOWER(CONCAT(t.titulo, ' ', COALESCE(a.nombre, ''), ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) LIKE LOWER(CONCAT('%', :t3, '%'))
            AND LOWER(CONCAT(t.titulo, ' ', COALESCE(a.nombre, ''), ' ', COALESCE(a.ap, ''), ' ', COALESCE(a.am, ''))) LIKE LOWER(CONCAT('%', :t4, '%'))
            AND (:coda IS NULL OR t.coda = :coda)
            AND (:code IS NULL OR t.code = :code)
            AND (:codtipo IS NULL OR tt.id.codtipo = :codtipo)
            AND (:estado IS NULL OR t.estado = :estado)
        ORDER BY t.titulo
        """)
    List<Texto> buscarPorPalabras(
            @Param("t1") String t1,
            @Param("t2") String t2,
            @Param("t3") String t3,
            @Param("t4") String t4,
            @Param("coda") Integer coda,
            @Param("code") Integer code,
            @Param("codtipo") Integer codtipo,
            @Param("estado") Integer estado);

    default List<Texto> buscar(String filtro, Integer coda, Integer code, Integer codtipo, Integer estado) {
        String[] t = FiltroPalabras.de(filtro, 4);
        return buscarPorPalabras(t[0], t[1], t[2], t[3], coda, code, codtipo, estado);
    }
}
