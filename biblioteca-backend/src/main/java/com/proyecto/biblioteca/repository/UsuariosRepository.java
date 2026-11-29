package com.proyecto.biblioteca.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.proyecto.biblioteca.model.Usuario;

public interface UsuariosRepository
        extends JpaRepository<Usuario, String> {

    Optional<Usuario> findByLogin(String login);
    Optional<Usuario> findByCodper(Integer codper);
    boolean existsByLoginIgnoreCase(String login);

}