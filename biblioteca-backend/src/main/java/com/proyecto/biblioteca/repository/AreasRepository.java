package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.Area;

public interface AreasRepository extends JpaRepository<Area, Integer> {

    @Query("""
        SELECT a
        FROM Area a
        WHERE
            (
                :filtro = ''
                OR LOWER(a.nombre) LIKE LOWER(CONCAT('%', :filtro, '%'))
            )
            AND (:estado IS NULL OR a.estado = :estado)
        ORDER BY a.nombre
        """)
    List<Area> buscar(
            @Param("filtro") String filtro,
            @Param("estado") Integer estado);
}
