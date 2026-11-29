package com.proyecto.biblioteca.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.dto.AsignacionDto.Hijo;
import com.proyecto.biblioteca.dto.AsignacionDto.Padre;
import com.proyecto.biblioteca.service.AsignacionesService;
import com.proyecto.biblioteca.service.ReglaNegocioException;

/**
 * B-17, B-18 y B-19.  {tipo} = procesos-menu | menus-rol | roles-usuario
 *
 *   GET    /asignaciones/{tipo}/padres?filtro=
 *   GET    /asignaciones/{tipo}/{padre}/hijos?filtro=&modo=si|no|todos
 *   PUT    /asignaciones/{tipo}/{padre}/{hijo}     (marcar)
 *   DELETE /asignaciones/{tipo}/{padre}/{hijo}     (desmarcar)
 */
@RestController
@RequestMapping("/asignaciones")
public class AsignacionesController {

    private final AsignacionesService service;

    public AsignacionesController(AsignacionesService service) {
        this.service = service;
    }

    @GetMapping("/{tipo}/padres")
    public List<Padre> padres(
            @PathVariable String tipo,
            @RequestParam(required = false) String filtro) {
        return service.listarPadres(tipo, filtro);
    }

    @GetMapping("/{tipo}/{padre}/hijos")
    public List<Hijo> hijos(
            @PathVariable String tipo,
            @PathVariable String padre,
            @RequestParam(required = false) String filtro,
            @RequestParam(defaultValue = "todos") String modo) {
        return service.listarHijos(tipo, padre, filtro, modo);
    }

    @PutMapping("/{tipo}/{padre}/{hijo}")
    public ResponseEntity<Void> asignar(
            @PathVariable String tipo,
            @PathVariable String padre,
            @PathVariable int hijo) {
        service.asignar(tipo, padre, hijo);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{tipo}/{padre}/{hijo}")
    public ResponseEntity<Void> quitar(
            @PathVariable String tipo,
            @PathVariable String padre,
            @PathVariable int hijo) {
        service.quitar(tipo, padre, hijo);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> reglaDeNegocio(ReglaNegocioException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensaje", e.getMessage()));
    }
}
