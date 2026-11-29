package com.proyecto.biblioteca.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.proyecto.biblioteca.dto.PaginaPersonasResponse;
import com.proyecto.biblioteca.dto.PersonaRequest;
import com.proyecto.biblioteca.dto.DatosAccesoRequest;
import com.proyecto.biblioteca.dto.ModificarAccesoRequest;
import com.proyecto.biblioteca.model.Persona;
import com.proyecto.biblioteca.service.GestionUsuariosService;


@RestController
@RequestMapping("/gestion-usuarios")
public class GestionUsuariosController {

    private final GestionUsuariosService gestionUsuariosService;

    public GestionUsuariosController(
            GestionUsuariosService gestionUsuariosService) {
        this.gestionUsuariosService = gestionUsuariosService;
    }

    @GetMapping
    public PaginaPersonasResponse listar(
            @RequestParam(defaultValue = "") String filtro,
            @RequestParam(defaultValue = "activos") String estado,
            @RequestParam(defaultValue = "") String tipoper,
            @RequestParam(defaultValue = "1") int pagina) {

        return gestionUsuariosService.listar(
                filtro,
                estado,
                tipoper,
                pagina);
    }
    @PostMapping
    public ResponseEntity<Persona> adicionar(
            @RequestBody PersonaRequest request) {

        Persona persona = gestionUsuariosService.adicionar(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(persona);
    }
	 @PutMapping("/{codper}")
	 public ResponseEntity<Persona> modificar(
	         @PathVariable Integer codper,
	         @RequestBody PersonaRequest request) {
	
	     Persona persona = gestionUsuariosService.modificar(codper, request);
	     if (persona == null) {
	         return ResponseEntity.notFound().build();
	     }
	
	     return ResponseEntity.ok(persona);
	 }

	@PutMapping("/{codper}/eliminar")
	public ResponseEntity<Persona> eliminar(
	      @PathVariable Integer codper) {
	  Persona persona = gestionUsuariosService.eliminar(codper);
	  if (persona == null) {
	      return ResponseEntity.notFound().build();
	  }
	
	  return ResponseEntity.ok(persona);
	}

	@PutMapping("/{codper}/habilitar")
	public ResponseEntity<Persona> habilitar(
	     @PathVariable Integer codper) {
	
	 Persona persona = gestionUsuariosService.habilitar(codper);
	
	 if (persona == null) {
	     return ResponseEntity.notFound().build();
	 }
	
	 return ResponseEntity.ok(persona);
	}

	@PostMapping("/{codper}/acceso")
	public ResponseEntity<Void> asignarAcceso(
	        @PathVariable Integer codper,
	        @RequestBody DatosAccesoRequest request) {
	    boolean exito = gestionUsuariosService.asignarAcceso(
	            codper, request.getLogin(), request.getPassword());
	
	    if (!exito) {
	        return ResponseEntity.notFound().build();
	    }
	
	    return ResponseEntity.status(HttpStatus.CREATED).build();
	}

	@PutMapping("/{codper}/acceso")
	public ResponseEntity<Void> modificarAcceso(
	        @PathVariable Integer codper,
	        @RequestBody ModificarAccesoRequest request) {
	
	    boolean exito = gestionUsuariosService.modificarAcceso(
	            codper, request.getPassword());
	
	    if (!exito) {
	        return ResponseEntity.notFound().build();
	    }
	
	    return ResponseEntity.ok().build();
	}
}