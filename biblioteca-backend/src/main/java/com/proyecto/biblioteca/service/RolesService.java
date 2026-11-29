package com.proyecto.biblioteca.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.proyecto.biblioteca.dto.MenuProcesoResponse;
import com.proyecto.biblioteca.model.Rol;
import com.proyecto.biblioteca.repository.MenusRepository;
import com.proyecto.biblioteca.repository.RolesRepository;

@Service
public class RolesService {

    private final RolesRepository rolesRepository;
    private final MenusRepository menusRepository;

    public RolesService(
            RolesRepository rolesRepository,
            MenusRepository menusRepository) {

        this.rolesRepository = rolesRepository;
        this.menusRepository = menusRepository;
    }

    public List<Rol> buscarPorUsuario(String login) {
        return rolesRepository.buscarPorUsuario(login);
    }

    public List<MenuProcesoResponse> buscarMenusPorRol(Integer codr) {
        return menusRepository.buscarPorRol(codr);
    }
}