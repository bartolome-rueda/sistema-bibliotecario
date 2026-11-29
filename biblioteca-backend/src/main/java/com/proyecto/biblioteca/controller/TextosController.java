package com.proyecto.biblioteca.controller;

import java.io.IOException;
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
import org.springframework.web.multipart.MultipartFile;

import com.proyecto.biblioteca.dto.TextoRequest;
import com.proyecto.biblioteca.dto.TextoResponse;
import com.proyecto.biblioteca.service.TextosService;

/**
 * B-10. GESTION TEXTOS
 * B-10.1. ADICIONAR NUEVO TEXTO
 * B-10.2. MODIFICAR DATOS DE TEXTOS
 * B-10.3. ELIMINAR DATOS DEL TEXTO
 * B-10.4. HABILITAR TEXTOS ELIMINADOS
 */
@RestController
@RequestMapping("/textos")
public class TextosController {

    private final TextosService textosService;

    public TextosController(TextosService textosService) {
        this.textosService = textosService;
    }

    @GetMapping
    public List<TextoResponse> listar(
            @RequestParam(required = false, defaultValue = "") String filtro,
            @RequestParam(required = false) Integer coda,
            @RequestParam(required = false) Integer code,
            @RequestParam(required = false) Integer codtipo,
            @RequestParam(required = false, defaultValue = "activos") String estado) {

        return textosService.buscar(filtro, coda, code, codtipo, estado);
    }

    @PostMapping
    public ResponseEntity<TextoResponse> registrar(@RequestBody TextoRequest request) {
        TextoResponse respuesta = textosService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PutMapping("/{codt}")
    public ResponseEntity<TextoResponse> modificar(
            @PathVariable Integer codt,
            @RequestBody TextoRequest request) {

        TextoResponse respuesta = textosService.modificar(codt, request);

        if (respuesta == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{codt}/eliminar")
    public ResponseEntity<TextoResponse> eliminar(@PathVariable Integer codt) {

        TextoResponse respuesta = textosService.eliminar(codt);

        if (respuesta == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(respuesta);
    }

    @PutMapping("/{codt}/habilitar")
    public ResponseEntity<TextoResponse> habilitar(@PathVariable Integer codt) {

        TextoResponse respuesta = textosService.habilitar(codt);

        if (respuesta == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(respuesta);
    }

    // B-10.1/B-10.2: subir documento digital (Tipo con SW = 1)
    @PostMapping("/{codt}/documento")
    public ResponseEntity<?> subirDocumento(
            @PathVariable Integer codt,
            @RequestParam("codtipo") Integer codtipo,
            @RequestParam("archivo") MultipartFile archivo) {

        String nombreArchivo;

        try {
            nombreArchivo = textosService.subirDocumento(codt, codtipo, archivo);
        } catch (IllegalArgumentException | IOException error) {
            return ResponseEntity.badRequest().body(error.getMessage());
        }

        if (nombreArchivo == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(new DocumentoResponse(nombreArchivo));
    }

    /** Respuesta simple con el nombre del documento subido. */
    static class DocumentoResponse {

        private final String documento;

        DocumentoResponse(String documento) {
            this.documento = documento;
        }

        public String getDocumento() {
            return documento;
        }
    }
}
