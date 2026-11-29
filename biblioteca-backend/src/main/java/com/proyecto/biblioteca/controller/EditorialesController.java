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

import com.proyecto.biblioteca.model.Editorial;
import com.proyecto.biblioteca.service.EditorialesService;

/**
 * B-7. GESTION EDITORIALES
 * B-7.1. ADICIONAR EDITORIALES
 * B-7.2. MODIFICAR EDITORIALES
 */
@RestController
@RequestMapping("/editoriales")
public class EditorialesController {

    private final EditorialesService editorialesService;

    public EditorialesController(EditorialesService editorialesService) {
        this.editorialesService = editorialesService;
    }

    @GetMapping
    public List<Editorial> listar(
            @RequestParam(required = false, defaultValue = "activos") String estado) {
        return editorialesService.buscar("", estado);
    }

    @GetMapping("/buscar")
    public List<Editorial> buscar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false, defaultValue = "activos") String estado) {
        return editorialesService.buscar(filtro, estado);
    }

    @PostMapping
    public ResponseEntity<Editorial> registrar(@RequestBody Editorial area) {
        Editorial guardada = editorialesService.registrar(area);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{code}")
    public ResponseEntity<Editorial> modificar(
            @PathVariable Integer code,
            @RequestBody Editorial area) {

        Editorial modificada = editorialesService.modificar(code, area);

        if (modificada == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(modificada);
    }

    @PutMapping("/{code}/eliminar")
    public ResponseEntity<Editorial> eliminar(@PathVariable Integer code) {

        Editorial area = editorialesService.eliminar(code);

        if (area == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(area);
    }

    @PutMapping("/{code}/habilitar")
    public ResponseEntity<Editorial> habilitar(@PathVariable Integer code) {

        Editorial area = editorialesService.habilitar(code);

        if (area == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(area);
    }
}
