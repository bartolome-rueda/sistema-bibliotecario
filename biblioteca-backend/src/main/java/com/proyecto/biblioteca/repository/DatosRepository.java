package com.proyecto.biblioteca.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proyecto.biblioteca.model.Dato;

public interface DatosRepository extends JpaRepository<Dato, Integer> {
    Optional<Dato> findByCodper(Integer codper);

}