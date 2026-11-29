package com.proyecto.biblioteca.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.Escribe;
import com.proyecto.biblioteca.model.EscribeId;

public interface EscribeRepository extends JpaRepository<Escribe, EscribeId> {

    List<Escribe> findByIdCodt(Integer codt);

    void deleteByIdCodt(Integer codt);
}
