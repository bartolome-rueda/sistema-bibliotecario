package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.proyecto.biblioteca.model.Telefono;
import com.proyecto.biblioteca.model.TelefonoId;

public interface TelefonosRepository
        extends JpaRepository<Telefono, TelefonoId> {

    List<Telefono> findByCodper(Integer codper);
    void deleteByCodper(Integer codper);
}