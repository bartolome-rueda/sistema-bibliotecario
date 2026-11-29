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

import com.proyecto.biblioteca.model.Tipo;
import com.proyecto.biblioteca.service.TiposService;

/**
 * B-8. GESTION DE TIPOS
 * B-8.1. ADICIONAR TIPOS
 * B-8.2. MODIFICAR DATOS DE TIPOS DE TEXTO
 */
@RestController
@RequestMapping("/tipos")
public class TiposController {

    private final TiposService tiposService;

    public TiposController(TiposService tiposService) {
        this.tiposService = tiposService;
    }

    @GetMapping
    public List<Tipo> listar(
            @RequestParam(required = false, defaultValue = "activos") String estado) {
        return tiposService.buscar("", estado);
    }

    @GetMapping("/buscar")
    public List<Tipo> buscar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false, defaultValue = "activos") String estado) {
        return tiposService.buscar(filtro, estado);
    }

    @PostMapping
    public ResponseEntity<Tipo> registrar(@RequestBody Tipo tipo) {
        Tipo guardada = tiposService.registrar(tipo);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{codtipo}")
    public ResponseEntity<Tipo> modificar(
            @PathVariable Integer codtipo,
            @RequestBody Tipo tipo) {

        Tipo modificada = tiposService.modificar(codtipo, tipo);

        if (modificada == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(modificada);
    }

    @PutMapping("/{codtipo}/eliminar")
    public ResponseEntity<Tipo> eliminar(@PathVariable Integer codtipo) {

        Tipo tipo = tiposService.eliminar(codtipo);

        if (tipo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(tipo);
    }

    @PutMapping("/{codtipo}/habilitar")
    public ResponseEntity<Tipo> habilitar(@PathVariable Integer codtipo) {

        Tipo tipo = tiposService.habilitar(codtipo);

        if (tipo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(tipo);
    }
}
