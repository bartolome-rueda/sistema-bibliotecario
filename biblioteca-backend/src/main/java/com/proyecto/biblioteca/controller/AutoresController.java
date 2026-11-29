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

import com.proyecto.biblioteca.model.Autor;
import com.proyecto.biblioteca.service.AutoresService;

/**
 * B-9. GESTION AUTORES
 * B-9.1. ADICIONAR NUEVO AUTOR
 * B-9.2. MODIFICAR DATOS DE PERSONAS (Autor)
 * B-9.3. ELIMINAR DATOS DE AUTORES
 * B-9.4. HABILITAR AUTORES ELIMINADOS
 */
@RestController
@RequestMapping("/autores")
public class AutoresController {

    private final AutoresService autoresService;

    public AutoresController(AutoresService autoresService) {
        this.autoresService = autoresService;
    }

    @GetMapping
    public List<Autor> listar(
            @RequestParam(required = false, defaultValue = "activos") String estado) {
        return autoresService.buscar("", estado);
    }

    @GetMapping("/buscar")
    public List<Autor> buscar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(required = false, defaultValue = "activos") String estado) {
        return autoresService.buscar(filtro, estado);
    }

    @PostMapping
    public ResponseEntity<Autor> registrar(@RequestBody Autor autor) {
        Autor guardado = autoresService.registrar(autor);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{coda}")
    public ResponseEntity<Autor> modificar(
            @PathVariable Integer coda,
            @RequestBody Autor autor) {

        Autor modificado = autoresService.modificar(coda, autor);

        if (modificado == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(modificado);
    }

    @PutMapping("/{coda}/eliminar")
    public ResponseEntity<Autor> eliminar(@PathVariable Integer coda) {

        Autor autor = autoresService.eliminar(coda);

        if (autor == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(autor);
    }

    @PutMapping("/{coda}/habilitar")
    public ResponseEntity<Autor> habilitar(@PathVariable Integer coda) {

        Autor autor = autoresService.habilitar(coda);

        if (autor == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(autor);
    }
}
