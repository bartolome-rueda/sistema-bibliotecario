package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.Ejemplar;

public interface EjemplaresRepository extends JpaRepository<Ejemplar, Integer> {

    List<Ejemplar> findByCodtAndEstadoOrderByCodinv(Integer codt, Integer estado);
}
