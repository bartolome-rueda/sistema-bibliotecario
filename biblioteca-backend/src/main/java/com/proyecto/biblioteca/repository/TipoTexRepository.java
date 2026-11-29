package com.proyecto.biblioteca.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.proyecto.biblioteca.model.TipoTex;
import com.proyecto.biblioteca.model.TipoTexId;

public interface TipoTexRepository extends JpaRepository<TipoTex, TipoTexId> {

    List<TipoTex> findByIdCodt(Integer codt);

    Optional<TipoTex> findFirstByIdCodt(Integer codt);

    void deleteByIdCodt(Integer codt);
}
