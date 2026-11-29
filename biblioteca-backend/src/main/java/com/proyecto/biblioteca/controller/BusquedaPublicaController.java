package com.proyecto.biblioteca.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.dto.BusquedaPublicaDto.Ejemplar;
import com.proyecto.biblioteca.dto.BusquedaPublicaDto.Opcion;
import com.proyecto.biblioteca.dto.BusquedaPublicaDto.Pagina;
import com.proyecto.biblioteca.service.BusquedaPublicaService;

/**
 * B-20 / B-20.1. Endpoints PUBLICOS (GET /publico/** esta en permitAll).
 */
@RestController
@RequestMapping("/publico")
public class BusquedaPublicaController {

    private final BusquedaPublicaService service;

    public BusquedaPublicaController(BusquedaPublicaService service) {
        this.service = service;
    }

    @GetMapping("/ejemplares-digitales")
    public Pagina buscar(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String autor,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(defaultValue = "1") int pagina) {
        return service.buscar(titulo, autor, coda, code, codtipo, pagina);
    }

    @GetMapping("/ejemplares-digitales/{codt}/{codtipo}")
    public ResponseEntity<Ejemplar> obtener(@PathVariable int codt, @PathVariable int codtipo) {
        return service.obtener(codt, codtipo)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/areas")
    public List<Opcion> areas() { return service.areas(); }

    @GetMapping("/editoriales")
    public List<Opcion> editoriales() { return service.editoriales(); }

    @GetMapping("/tipos")
    public List<Opcion> tipos() { return service.tiposDigitales(); }
}
