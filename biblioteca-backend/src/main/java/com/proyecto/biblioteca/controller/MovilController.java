package com.proyecto.biblioteca.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.dto.MovilDto.PrestamoDetalle;
import com.proyecto.biblioteca.dto.MovilDto.PrestamoResumen;
import com.proyecto.biblioteca.service.MovilService;
import com.proyecto.biblioteca.dto.MovilDto.Perfil;

/**
 * Modulo movil (seccion 8 del documento): prestamos del usuario conectado.
 * El usuario se toma del token (authentication.getName() = LOGIN).
 */
@RestController
@RequestMapping("/movil")
public class MovilController {

    private final MovilService movilService;

    public MovilController(MovilService movilService) {
        this.movilService = movilService;
    }
    @GetMapping("/perfil")
    public ResponseEntity<Perfil> perfil(Authentication authentication) {
        Perfil perfil = movilService.perfil(authentication.getName());
        return perfil == null ? ResponseEntity.notFound().build() : ResponseEntity.ok(perfil);
    }

    /** Lista de prestamos del usuario conectado. */
    @GetMapping("/prestamos")
    public List<PrestamoResumen> prestamos(Authentication authentication) {
        return movilService.listar(authentication.getName());
    }

    /** Detalle de un prestamo (libros, autores, bibliotecario). 404 si no es del usuario. */
    @GetMapping("/prestamos/{codp}")
    public ResponseEntity<PrestamoDetalle> detalle(
            @PathVariable Integer codp,
            Authentication authentication) {

        PrestamoDetalle detalle = movilService.detalle(authentication.getName(), codp);
        if (detalle == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(detalle);
    }
}
