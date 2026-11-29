package com.proyecto.biblioteca.controller;

import java.io.IOException;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.proyecto.biblioteca.dto.PersonaDetalleResponse; 
import com.proyecto.biblioteca.dto.FotoResponse;
import com.proyecto.biblioteca.model.Persona;
import com.proyecto.biblioteca.service.PersonasService;

@RestController
@RequestMapping("/personas")
public class PersonasController {

    private final PersonasService personasService;
    public PersonasController(
            PersonasService personasService) {
        this.personasService = personasService;
    }
    @GetMapping("/{codper}")
    public ResponseEntity<Persona> buscarPorId(
            @PathVariable Integer codper) {
        Optional<Persona> persona =
                personasService.buscarPorId(codper);
        if (persona.isPresent()) {
            return ResponseEntity.ok(persona.get());
        }
        return ResponseEntity.notFound().build();
    }
	@GetMapping("/{codper}/detalle")
	public ResponseEntity<PersonaDetalleResponse> obtenerDetalle(
	      @PathVariable Integer codper) {
		
	  Optional<PersonaDetalleResponse> detalle =
	          personasService.obtenerDetalle(codper);
	
	  if (detalle.isEmpty()) {
	      return ResponseEntity.notFound().build();
	  }
	
	  return ResponseEntity.ok(detalle.get());
	}
	
	@PostMapping("/{codper}/foto")
	public ResponseEntity<?> subirFoto(
	        @PathVariable Integer codper,
	        @RequestParam("archivo") MultipartFile archivo) {
	
	    Persona persona;
	
	    try {
	        persona = personasService.modificarFoto(codper, archivo);
	    } catch (IllegalArgumentException | IOException error) {
	        return ResponseEntity
	                .badRequest()
	                .body(error.getMessage());
	    }
	
	    if (persona == null) {
	        return ResponseEntity.notFound().build();
	    }
	    return ResponseEntity.ok(new FotoResponse(persona.getFoto()));
		}
}