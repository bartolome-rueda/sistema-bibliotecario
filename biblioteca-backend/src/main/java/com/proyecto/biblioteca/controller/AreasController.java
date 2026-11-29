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

import com.proyecto.biblioteca.model.Area;
import com.proyecto.biblioteca.service.AreasService;

/**
 * B-6. GESTION AREAS
 * B-6.1. ADICIONAR AREAS
 * B-6.2. MODIFICAR AREAS
 */
@RestController
@RequestMapping("/areas")
public class AreasController {

    private final AreasService areasService;
    public AreasController(AreasService areasService) {
        this.areasService = areasService;
    }

    @GetMapping
    public List<Area> listar(
            @RequestParam(required = false, defaultValue = "activos") String estado) {
        return areasService.buscar("", estado);
    }

    @GetMapping("/buscar")
    public List<Area> buscar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false, defaultValue = "activos") String estado) {
        return areasService.buscar(filtro, estado);
    }

    @PostMapping
    public ResponseEntity<Area> registrar(@RequestBody Area area) {
        Area guardada = areasService.registrar(area);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{coda}")
    public ResponseEntity<Area> modificar(
            @PathVariable Integer coda,
            @RequestBody Area area) {

        Area modificada = areasService.modificar(coda, area);
        if (modificada == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(modificada);
    }

    @PutMapping("/{coda}/eliminar")
    public ResponseEntity<Area> eliminar(@PathVariable Integer coda) {

        Area area = areasService.eliminar(coda);
        if (area == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(area);
    }

    @PutMapping("/{coda}/habilitar")
    public ResponseEntity<Area> habilitar(@PathVariable Integer coda) {

        Area area = areasService.habilitar(coda);
        if (area == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(area);
    }
}
