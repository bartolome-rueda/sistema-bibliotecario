package com.proyecto.biblioteca.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.dto.MenuProcesoResponse;
import com.proyecto.biblioteca.model.Rol;
import com.proyecto.biblioteca.service.RolesService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/roles")
public class RolesController {

    private final RolesService rolesService;

    public RolesController(RolesService rolesService) {
        this.rolesService = rolesService;
    }

    @GetMapping("/usuario/{login}")
    public ResponseEntity<List<Rol>> buscarPorUsuario(
            @PathVariable String login,
            Authentication authentication) {
        // Solo se pueden consultar los roles del propio usuario conectado.
        if (!login.equals(authentication.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No puede consultar los roles de otro usuario");
        }
        List<Rol> roles = rolesService.buscarPorUsuario(login);
        return ResponseEntity.ok(roles);
    }
    @GetMapping("/menus/{codr}")
    public List<MenuProcesoResponse> obtenerMenusPorRol(
            @PathVariable Integer codr,
            Authentication authentication) {
        // Solo se pueden consultar los menús de un rol asignado al usuario conectado.
        boolean tieneRol = rolesService.buscarPorUsuario(authentication.getName())
                .stream()
                .anyMatch(r -> codr.equals(r.getCodr()));
        if (!tieneRol) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "El rol no está asignado al usuario conectado");
        }
        return rolesService.buscarMenusPorRol(codr);
    }
}