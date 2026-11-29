package com.proyecto.biblioteca.repository;

import com.proyecto.biblioteca.model.Proceso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcesosRepository extends JpaRepository<Proceso, Integer> {
}