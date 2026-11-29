package com.proyecto.biblioteca.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.dto.CirculacionDto.DetalleDevolucion;
import com.proyecto.biblioteca.dto.CirculacionDto.Devolucion;
import com.proyecto.biblioteca.dto.CirculacionDto.DevolucionRequest;
import com.proyecto.biblioteca.dto.CirculacionDto.Prestamo;
import com.proyecto.biblioteca.service.CirculacionException;
import com.proyecto.biblioteca.service.CirculacionService;

/** B-13 (devoluciones) y B-14 (anulación de devoluciones). */
@RestController
@RequestMapping("/devoluciones")
public class DevolucionesController {

    private final CirculacionService service;

    public DevolucionesController(CirculacionService service) {
        this.service = service;
    }

    // ---- B-13 ----

    @GetMapping("/prestamos")
    public List<Prestamo> prestamos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(required = false) String estudiante,
            @RequestParam(required = false) String codinv,
            @RequestParam(defaultValue = "prestados") String estado) {
        return service.listarPrestamosParaDevolucion(inicio, fin, estudiante, codinv, estado);
    }

    @PostMapping
    public Devolucion registrar(@RequestBody DevolucionRequest request) {
        return service.registrarDevolucion(request);
    }

    // ---- B-14 ----

    @GetMapping
    public List<Devolucion> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(required = false) String estudiante,
            @RequestParam(defaultValue = "activos") String estado) {
        return service.listarDevoluciones(inicio, fin, estudiante, estado);
    }

    @GetMapping("/{codd}/detalle")
    public List<DetalleDevolucion> detalle(@PathVariable int codd) {
        return service.detalleDevolucion(codd);
    }

    @PutMapping("/{codd}/anular")
    public ResponseEntity<Void> anular(@PathVariable int codd) {
        service.anularDevolucion(codd);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(CirculacionException.class)
    public ResponseEntity<Map<String, String>> reglaDeNegocio(CirculacionException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensaje", e.getMessage()));
    }
}
