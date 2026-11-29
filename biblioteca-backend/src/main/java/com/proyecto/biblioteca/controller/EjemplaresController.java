package com.proyecto.biblioteca.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.dto.EjemplarRequest;
import com.proyecto.biblioteca.dto.ModificarEjemplarRequest;
import com.proyecto.biblioteca.model.Ejemplar;
import com.proyecto.biblioteca.service.EjemplaresService;

/**
 * B-11. GESTION DE EJEMPLARES
 * B-11.1. ADICIONAR NUEVO EJEMPLAR
 * B-11.2. MODIFICAR DATOS DE EJEMPLAR
 * B-11.3. ELIMINAR DATOS DEL EJEMPLAR
 * B-11.4. HABILITAR EJEMPLARES ELIMINADOS
 */
@RestController
@RequestMapping("/ejemplares")
public class EjemplaresController {

    private final EjemplaresService ejemplaresService;

    public EjemplaresController(EjemplaresService ejemplaresService) {
        this.ejemplaresService = ejemplaresService;
    }
    

    @GetMapping
    public List<Ejemplar> listarPorTexto(
            @RequestParam Integer codt,
            @RequestParam(defaultValue = "activos") String estado) {

        return ejemplaresService.listarPorTexto(codt, estado);
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody EjemplarRequest request) {

        try {
            Ejemplar ejemplar = ejemplaresService.registrar(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(ejemplar);
        } catch (IllegalArgumentException error) {
            return ResponseEntity.badRequest().body(error.getMessage());
        }
    }

    @PutMapping("/{codinv}")
    public ResponseEntity<?> modificar(
            @PathVariable Integer codinv,
            @RequestBody ModificarEjemplarRequest request) {

        try {

            Ejemplar ejemplar = ejemplaresService.modificar(codinv, request.getCodinv());

            if (ejemplar == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(ejemplar);

        } catch (IllegalArgumentException error) {
            return ResponseEntity.badRequest().body(error.getMessage());
        }
    }

    @PutMapping("/{codinv}/eliminar")
    public ResponseEntity<?> eliminar(@PathVariable Integer codinv) {

        try {
            Ejemplar ejemplar = ejemplaresService.eliminar(codinv);

            if (ejemplar == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(ejemplar);

        } catch (IllegalArgumentException error) {
            return ResponseEntity.badRequest().body(error.getMessage());
        }
    }

    @PutMapping("/{codinv}/habilitar")
    public ResponseEntity<Ejemplar> habilitar(@PathVariable Integer codinv) {

        Ejemplar ejemplar = ejemplaresService.habilitar(codinv);

        if (ejemplar == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(ejemplar);
    }
}