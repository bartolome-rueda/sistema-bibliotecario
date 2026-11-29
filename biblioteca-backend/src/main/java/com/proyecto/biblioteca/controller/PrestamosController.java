package com.proyecto.biblioteca.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proyecto.biblioteca.dto.CirculacionDto.DetallePrestamo;
import com.proyecto.biblioteca.dto.CirculacionDto.Prestamo;
import com.proyecto.biblioteca.dto.CirculacionDto.PrestamoRequest;
import com.proyecto.biblioteca.service.CirculacionException;
import com.proyecto.biblioteca.service.CirculacionService;

/** B-12 (con B-12.1 y B-12.2) + listas auxiliares: /estudiantes y /ejemplares/libres. */
@RestController
public class PrestamosController {

    private final CirculacionService service;

    public PrestamosController(CirculacionService service) {
        this.service = service;
    }

    @GetMapping("/estudiantes")
    public Object estudiantes() {
        return service.listarEstudiantes();
    }

    @GetMapping("/ejemplares/libres")
    public Object ejemplaresLibres() {
        return service.listarEjemplaresLibres();
    }

    @GetMapping("/prestamos")
    public List<Prestamo> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(required = false) String estudiante,
            @RequestParam(defaultValue = "activos") String estado) {
        return service.listarPrestamos(inicio, fin, estudiante, estado);
    }

    @GetMapping("/prestamos/{codp}/detalle")
    public List<DetallePrestamo> detalle(@PathVariable int codp) {
        return service.detallePrestamo(codp);
    }

    @PostMapping("/prestamos")
    public Prestamo registrar(@RequestBody PrestamoRequest request) {
        return service.registrarPrestamo(request);
    }

    @PutMapping("/prestamos/{codp}/eliminar")
    public ResponseEntity<Void> eliminar(@PathVariable int codp) {
        service.eliminarPrestamo(codp);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(CirculacionException.class)
    public ResponseEntity<Map<String, String>> reglaDeNegocio(CirculacionException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("mensaje", e.getMessage()));
    }
}
