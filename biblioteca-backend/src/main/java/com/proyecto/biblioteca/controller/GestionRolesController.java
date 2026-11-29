package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.dto.SeguridadDto.NombreRequest;
import com.proyecto.biblioteca.dto.SeguridadDto.RolGestion;
import com.proyecto.biblioteca.service.GestionSeguridadService;
import com.proyecto.biblioteca.service.ReglaNegocioException;

@RestController
@RequestMapping("/gestion-roles")
public class GestionRolesController {

    private final GestionSeguridadService service;

    public GestionRolesController(GestionSeguridadService service) {
        this.service = service;
    }

    @GetMapping
    public List<RolGestion> listar(
            @RequestParam(required = false) String filtro,
            @RequestParam(defaultValue = "activos") String estado) {
        return service.listarRoles(filtro, estado);
    }

    @PostMapping
    public RolGestion registrar(@RequestBody NombreRequest request) {
        return service.registrarRol(request.nombre());
    }

    @PutMapping("/{codr}")
    public RolGestion modificar(@PathVariable int codr, @RequestBody NombreRequest request) {
        return service.modificarRol(codr, request.nombre());
    }

    @PutMapping("/{codr}/eliminar")
    public ResponseEntity<Void> eliminar(@PathVariable int codr) {
        service.eliminarRol(codr);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{codr}/habilitar")
    public ResponseEntity<Void> habilitar(@PathVariable int codr) {
        service.habilitarRol(codr);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> reglaDeNegocio(ReglaNegocioException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensaje", e.getMessage()));
    }
}
