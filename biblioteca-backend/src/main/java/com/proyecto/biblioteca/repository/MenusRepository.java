package com.proyecto.biblioteca.repository;

import com.proyecto.biblioteca.dto.MenuProcesoResponse;
import com.proyecto.biblioteca.model.Menu;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MenusRepository extends JpaRepository<Menu, Integer> {

    @Query("""
        SELECT new com.proyecto.biblioteca.dto.MenuProcesoResponse(
            m.codm,
            m.nombre,
            p.codp,
            p.nombre,
            p.enlace
        )
        FROM Menu m
        JOIN MenuProceso mp ON mp.id.codm = m.codm
        JOIN Proceso p ON mp.id.codp = p.codp
        JOIN RolMenu rm ON rm.id.codm = m.codm
        WHERE rm.id.codr = :codr
          AND m.estado = 1
          AND p.estado = 1
        ORDER BY m.codm, p.codp
        """)
    List<MenuProcesoResponse> buscarPorRol(@Param("codr") Integer codr);
}