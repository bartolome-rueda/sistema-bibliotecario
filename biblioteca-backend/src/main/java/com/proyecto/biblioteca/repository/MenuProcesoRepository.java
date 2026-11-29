package com.proyecto.biblioteca.repository;

import com.proyecto.biblioteca.model.MenuProceso;
import com.proyecto.biblioteca.model.MenuProcesoId;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MenuProcesoRepository extends JpaRepository<MenuProceso, MenuProcesoId> {
	
}