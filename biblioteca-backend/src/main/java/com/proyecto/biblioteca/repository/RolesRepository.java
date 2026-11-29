package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.proyecto.biblioteca.model.Rol;

public interface RolesRepository extends JpaRepository<Rol, Integer> {

    @Query("""
        SELECT r
        FROM Rol r
        JOIN RolUsuario ru ON ru.codr = r.codr
        WHERE ru.login = :login
          AND r.estado = 1
        ORDER BY r.codr
        """)
    List<Rol> buscarPorUsuario(
            @Param("login") String login);
}