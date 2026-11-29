package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.dto.SeguridadDto.NombreRequest;
import com.proyecto.biblioteca.dto.SeguridadDto.MenuGestion;
import com.proyecto.biblioteca.service.GestionSeguridadService;
import com.proyecto.biblioteca.service.ReglaNegocioException;

/** B-16. GESTION MENUS (B-16.1 adicionar, B-16.2 modificar, B-16.3 eliminar, B-16.4 habilitar). */
@RestController
@RequestMapping("/gestion-menus")
public class GestionMenusController {

    private final GestionSeguridadService service;

    public GestionMenusController(GestionSeguridadService service) {
        this.service = service;
    }

    @GetMapping
    public List<MenuGestion> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(defaultValue = "activos") String estado) {
        return service.listarMenus(filtro, estado);
    }

    @PostMapping
    public MenuGestion registrar(@RequestBody NombreRequest request) {
        return service.registrarMenu(request.nombre());
    }

    @PutMapping("/{codm}")
    public MenuGestion modificar(@PathVariable int codm, @RequestBody NombreRequest request) {
        return service.modificarMenu(codm, request.nombre());
    }

    @PutMapping("/{codm}/eliminar")
    public ResponseEntity<Void> eliminar(@PathVariable int codm) {
        service.eliminarMenu(codm);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{codm}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable int codm) {
        service.habilitarMenu(codm);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> reglaDeNegocio(ReglaNegocioException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensaje", e.getMessage()));
    }
}
