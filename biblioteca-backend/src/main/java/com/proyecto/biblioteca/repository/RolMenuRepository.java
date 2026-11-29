package com.proyecto.biblioteca.repository;

import com.proyecto.biblioteca.model.RolMenu;
import com.proyecto.biblioteca.model.RolMenuId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolMenuRepository extends JpaRepository<RolMenu, RolMenuId> {
}