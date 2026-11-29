package com.proyecto.biblioteca.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.proyecto.biblioteca.dto.LoginRequest;
import com.proyecto.biblioteca.dto.LoginResponse;
import com.proyecto.biblioteca.model.Usuario;
import com.proyecto.biblioteca.security.JwtService;
import com.proyecto.biblioteca.service.UsuariosService;
import com.proyecto.biblioteca.model.Persona;
import com.proyecto.biblioteca.repository.DatosRepository;
import com.proyecto.biblioteca.repository.PersonasRepository;
import com.proyecto.biblioteca.model.Dato;


import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
@RestController
@RequestMapping("/auth")
public class AuthController {

	private final UsuariosService usuariosService;
	private final JwtService jwtService;
	private final DatosRepository datosRepository;
	private final PersonasRepository personasRepository;

	public AuthController(
	        UsuariosService usuariosService,
	        JwtService jwtService,
	        DatosRepository datosRepository,
	        PersonasRepository personasRepository) {

	    this.usuariosService = usuariosService;
	    this.jwtService = jwtService;
	    this.datosRepository = datosRepository;
	    this.personasRepository = personasRepository;
	}
    
	/**
	 * Renovación de sesión: con un token todavía válido (lo exige Spring Security) entrega uno nuevo.
	 * Se vuelve a comprobar que el usuario y su persona sigan activos.
	 */
	@PostMapping("/renovar")
	public ResponseEntity<?> renovar(Authentication authentication) {

	    Optional<Usuario> usuarioOpt =
	            usuariosService.buscarPorLogin(authentication.getName());

	    if (usuarioOpt.isEmpty()
	            || usuarioOpt.get().getEstado() == null
	            || usuarioOpt.get().getEstado() != 1) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .body(Map.of("mensaje", "La sesión ya no es válida."));
	    }

	    Usuario usuario = usuarioOpt.get();
	    Optional<Persona> personaOpt = personasRepository.findById(usuario.getCodper());

	    if (personaOpt.isEmpty()
	            || personaOpt.get().getEstado() == null
	            || personaOpt.get().getEstado() != 1) {
	        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
	                .body(Map.of("mensaje", "La sesión ya no es válida."));
	    }

	    String token = jwtService.generarToken(usuario.getLogin(), usuario.getCodper());
	    return ResponseEntity.ok(Map.of("token", token));
	}

	@PostMapping("/login")
	public ResponseEntity<?> login(
	        @RequestBody LoginRequest request) {

	    try {

	        Usuario usuario =
	                usuariosService.autenticar(
	                        request.getLogin(),
	                        request.getPasswd()
	                );

	        if (usuario == null) {
	            return ResponseEntity
	                    .status(HttpStatus.UNAUTHORIZED)
	                    .body("Usuario o contraseña incorrectos");
	        }

	        String token =
	                jwtService.generarToken(
	                        usuario.getLogin(),
	                        usuario.getCodper()
	                );

	        Optional<Persona> personaOpt =
	                personasRepository.findById(usuario.getCodper());

	        if (personaOpt.isEmpty()) {
	            return ResponseEntity
	                    .status(HttpStatus.NOT_FOUND)
	                    .body("No se encontró la persona asociada al usuario");
	        }

	        Persona persona = personaOpt.get();
	        String user = String.join(
	                " ",
	                persona.getNombre(),
	                persona.getAp() != null ? persona.getAp() : "",
	                persona.getAm() != null ? persona.getAm() : ""
	        ).trim();
	        Integer cedula = null;
	        Optional<Dato> datoOpt =
	                datosRepository.findByCodper(usuario.getCodper());

	        if (datoOpt.isPresent()) {
	            cedula = datoOpt.get().getCi();
	        }
	        String fecha = LocalDate.now().toString();
	        LoginResponse response =
	                new LoginResponse(
	                        "Autenticación correcta",
	                        user,
	                        usuario.getLogin(),
	                        cedula,
	                        usuario.getCodper(),
	                        fecha,
	                        token
	                );

	        return ResponseEntity.ok(response);
	    } catch (
	            UsuariosService.UsuarioInactivoException e) {
	        return ResponseEntity
	                .status(HttpStatus.UNAUTHORIZED)
	                .body(e.getMessage());
	    }
	}
}