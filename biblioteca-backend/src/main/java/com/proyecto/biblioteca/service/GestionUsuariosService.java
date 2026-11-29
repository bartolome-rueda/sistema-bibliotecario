package com.proyecto.biblioteca.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import com.proyecto.biblioteca.dto.PaginaPersonasResponse;
import com.proyecto.biblioteca.dto.PersonaGestionResponse;
import com.proyecto.biblioteca.dto.UsuarioRequest;
import com.proyecto.biblioteca.model.Dato;
import com.proyecto.biblioteca.model.Persona;
import com.proyecto.biblioteca.model.Telefono;
import com.proyecto.biblioteca.model.Usuario;
import com.proyecto.biblioteca.repository.DatosRepository;
import com.proyecto.biblioteca.repository.PersonasRepository;
import com.proyecto.biblioteca.repository.TelefonosRepository;
import com.proyecto.biblioteca.repository.UsuariosRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import com.proyecto.biblioteca.dto.PersonaRequest;

@Service
public class GestionUsuariosService {

    private final PersonasRepository personasRepository;
    private final DatosRepository datosRepository;
    private final TelefonosRepository telefonosRepository;
    private final UsuariosRepository usuariosRepository;
    private final PersonasService personasService;
    private final UsuariosService usuariosService;

    public GestionUsuariosService(
            PersonasRepository personasRepository,
            DatosRepository datosRepository,
            TelefonosRepository telefonosRepository,
            UsuariosRepository usuariosRepository,
            PersonasService personasService,
            UsuariosService usuariosService) {

        this.personasRepository = personasRepository;
        this.datosRepository = datosRepository;
        this.telefonosRepository = telefonosRepository;
        this.usuariosRepository = usuariosRepository;
        this.personasService = personasService;
        this.usuariosService = usuariosService;
    }

    public PaginaPersonasResponse listar(
            String filtro,
            String estado,
            String tipoper,
            int pagina) {
        Integer estadoBD = convertirEstado(estado);

        int paginaBD = Math.max(pagina - 1, 0);
        Pageable pageable = PageRequest.of(paginaBD, 15);

        Page<Persona> resultado =
                personasRepository.buscar(
                        filtro == null ? "" : filtro,
                        estadoBD,
                        convertirTipoPersona(tipoper),
                        pageable
                );

        List<PersonaGestionResponse> respuesta =
                new ArrayList<>();

        for (Persona persona : resultado.getContent()) {

            PersonaGestionResponse dto =
                    construirRespuesta(persona);
            respuesta.add(dto);
        }
        return new PaginaPersonasResponse(
                respuesta,
                Math.max(1, resultado.getTotalPages()),
                resultado.getTotalElements());
    }

    private PersonaGestionResponse construirRespuesta(
            Persona persona) {

        PersonaGestionResponse dto =
                new PersonaGestionResponse();

        dto.setCodper(persona.getCodper());
        dto.setNombre(persona.getNombre());
        dto.setAp(persona.getAp());
        dto.setAm(persona.getAm());
        dto.setGenero(persona.getGenero());
        dto.setEstado(persona.getEstado());
        dto.setTipoper(persona.getTipoper());
        dto.setFoto(persona.getFoto());

        Optional<Dato> dato =
                datosRepository.findByCodper(
                        persona.getCodper()
                );

        if (dato.isPresent()) {
            dto.setCi(
                    dato.get().getCi().toString()
            );
        } else {
            dto.setCi(null);
        }

        List<Telefono> telefonos =
                telefonosRepository.findByCodper(
                        persona.getCodper()
                );

        List<String> numeros = new ArrayList<>();

        for (Telefono telefono : telefonos) {
            numeros.add(telefono.getNumero());
        }

        dto.setTelefonos(numeros);

        Optional<Usuario> usuario =
                usuariosRepository.findByCodper(persona.getCodper());

        if (usuario.isPresent()) {

            dto.setTieneAcceso(true);
            dto.setLogin(
                    usuario.get().getLogin()
            );

        } else {

            dto.setTieneAcceso(false);
            dto.setLogin(null);
        }

        return dto;
    }

    private Integer convertirEstado(String estado) {

        if (estado == null ||
            estado.equalsIgnoreCase("todos")) {

            return null;
        }

        if (estado.equalsIgnoreCase("activos")) {
            return 1;
        }

        if (estado.equalsIgnoreCase("bajas")) {
            return 0;
        }

        return null;
    }

    private String convertirTipoPersona(String tipoper) {

        if (tipoper == null ||
            tipoper.isBlank()) {

            return null;
        }

        return tipoper;
    }
    public Persona adicionar(PersonaRequest request) {
        return personasService.adicionar(request);
    }

	 public Persona modificar(Integer codper, PersonaRequest request) {
	     return personasService.modificar(codper, request);
	 }
	
	public Persona eliminar(Integer codper) {
	  return personasService.eliminar(codper);
	}
	
	public Persona habilitar(Integer codper) {
	 return personasService.habilitar(codper);
	}
	
	public boolean asignarAcceso(Integer codper, String login, String password) {
	
	    Optional<Persona> persona = personasRepository.findById(codper);
	    if (persona.isEmpty()) {
	        return false;
	    }
	
	    UsuarioRequest request = new UsuarioRequest();
	    request.setLogin(login);
	    request.setPasswd(password);
	    request.setEstado(1);
	    request.setCodper(codper);
	
	    usuariosService.adicionar(request);
	
	    return true;
	}
	
	public boolean modificarAcceso(Integer codper, String password) {
	
	    Optional<Usuario> usuario = usuariosRepository.findByCodper(codper);
	
	    if (usuario.isEmpty()) {
	        return false;
	    }
	
	    UsuarioRequest request = new UsuarioRequest();
	    request.setPasswd(password);
	    usuariosService.modificar(usuario.get().getLogin(), request);
	
	    return true;
	}
}
