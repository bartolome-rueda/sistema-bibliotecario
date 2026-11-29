package com.proyecto.biblioteca.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.proyecto.biblioteca.dto.PersonaRequest;
import com.proyecto.biblioteca.dto.PersonaDetalleResponse;
import com.proyecto.biblioteca.model.Usuario;
import com.proyecto.biblioteca.model.Dato;
import com.proyecto.biblioteca.model.Persona;
import com.proyecto.biblioteca.model.Telefono;
import com.proyecto.biblioteca.repository.DatosRepository;
import com.proyecto.biblioteca.repository.PersonasRepository;
import com.proyecto.biblioteca.repository.TelefonosRepository;
import com.proyecto.biblioteca.repository.UsuariosRepository;

@Service
public class PersonasService {

    private final Validaciones validaciones;
    private final PersonasRepository personasRepository;
    private final DatosRepository datosRepository;
    private final TelefonosRepository telefonosRepository;
    private final UsuariosRepository usuariosRepository;
    private final FotoService fotoService;
    private final JdbcTemplate jdbc;

    public PersonasService(
            PersonasRepository personasRepository,
            DatosRepository datosRepository,
            TelefonosRepository telefonosRepository,
            UsuariosRepository usuariosRepository,
            FotoService fotoService,
            Validaciones validaciones,
            JdbcTemplate jdbc) {
        this.jdbc = jdbc;
        this.validaciones = validaciones;

        this.personasRepository = personasRepository;
        this.datosRepository = datosRepository;
        this.telefonosRepository = telefonosRepository;
        this.usuariosRepository = usuariosRepository;
        this.fotoService = fotoService;
    }

    public List<Persona> listar() {
        return personasRepository.findAll();
    }
    public Optional<Persona> buscarPorId(Integer codper) {
        return personasRepository.findById(codper);
    }
    
    public Persona guardar(Persona persona) {
        return personasRepository.save(persona);
    }

    public Page<Persona> buscar(
            String filtro,
            Integer estado,
            String tipoper,
            int pagina,
            int cantidad) {

        Pageable pageable = PageRequest.of(pagina, cantidad);
        return personasRepository.buscar(
                filtro,
                estado,
                tipoper,
                pageable);
    }

    @Transactional
    public Persona adicionar(PersonaRequest request) {

        validar(request, null);

    	Persona persona = new Persona();

        persona.setNombre(request.getNombre());
        persona.setAp(request.getAp());
        persona.setAm(request.getAm());
        persona.setGenero(request.getGenero());
        persona.setEstado(1);
        persona.setTipoper(request.getTipoper());
        persona.setFoto(request.getFoto());

        Persona personaGuardada = personasRepository.save(persona);
        Integer codper = personaGuardada.getCodper();

        if (request.getCi() != null) {

            Dato dato = new Dato();
            dato.setCi(request.getCi());
            dato.setCodper(codper);

            datosRepository.save(dato);
        }
        
        if (request.getTelefonos() != null) {

            for (String numero : request.getTelefonos()) {
                if (numero == null || numero.isBlank()) {
                    continue;
                }

                Telefono telefono = new Telefono();
                telefono.setCodper(codper);
                telefono.setNumero(numero);

                telefonosRepository.save(telefono);
            }
        }

        return personaGuardada;
    }

    @Transactional
    public Persona modificar(
            Integer codper,
            PersonaRequest request) {

        Optional<Persona> personaExistente =
                personasRepository.findById(codper);

        if (personaExistente.isEmpty()) {
            return null;
        }

        validar(request, codper);

        Persona persona = personaExistente.get();
        persona.setNombre(request.getNombre());
        persona.setAp(request.getAp());
        persona.setAm(request.getAm());
        persona.setGenero(request.getGenero());
        persona.setTipoper(request.getTipoper());
        persona.setFoto(request.getFoto());

        Persona personaModificada = personasRepository.save(persona);
        Optional<Dato> datoExistente =
                datosRepository.findByCodper(codper);

        // CORRECCION 1: DATOS solo se reemplaza si la cedula realmente cambio.
        // Antes se borraba y recreaba siempre, y la FK fk_mprestamo_datos (MPRESTAMO.CI -> DATOS.CI)
        // impedia borrar la fila si la persona ya tenia prestamos.
        if (request.getCi() != null) {
            boolean cambioCi = datoExistente.isEmpty()
                    || !datoExistente.get().getCi().equals(request.getCi());
            if (cambioCi) {
                if (datoExistente.isPresent()) {
                    Integer prestamos = jdbc.queryForObject(
                            "SELECT COUNT(*) FROM MPRESTAMO WHERE CI = ?",
                            Integer.class, datoExistente.get().getCi());
                    if (prestamos != null && prestamos > 0) {
                        throw new IllegalArgumentException(
                                "No se puede cambiar la cédula: la persona tiene préstamos registrados.");
                    }
                    datosRepository.delete(datoExistente.get());
                }
                Dato nuevoDato = new Dato();
                nuevoDato.setCi(request.getCi());
                nuevoDato.setCodper(codper);
                datosRepository.save(nuevoDato);
            }
        }

        telefonosRepository.deleteByCodper(codper);
        if (request.getTelefonos() != null) {
            for (String numero : request.getTelefonos()) {
                if (numero == null || numero.isBlank()) {
                    continue;
                }

                Telefono telefono = new Telefono();
                telefono.setCodper(codper);
                telefono.setNumero(numero);

                telefonosRepository.save(telefono);
            }
        }

        return personaModificada;
    }

    @Transactional
    public Persona eliminar(Integer codper) {

        Optional<Persona> persona = personasRepository.findById(codper);

        if (persona.isEmpty()) {
            return null;
        }

        // Candado: nadie puede darse de baja a sí mismo (perdería el acceso al sistema)
        String login = SecurityContextHolder.getContext().getAuthentication() == null
                ? null : SecurityContextHolder.getContext().getAuthentication().getName();
        if (login != null) {
            Optional<Usuario> propio = usuariosRepository.findByLogin(login);
            if (propio.isPresent() && codper.equals(propio.get().getCodper())) {
                throw new IllegalArgumentException(
                        "No puede darse de baja a sí mismo: perdería el acceso al sistema.");
            }
        }

        Persona p = persona.get();
        p.setEstado(0);

        return personasRepository.save(p);
    }

    @Transactional
    public Persona habilitar(Integer codper) {

        Optional<Persona> persona = personasRepository.findById(codper);

        if (persona.isEmpty()) {
            return null;
        }

        Persona p = persona.get();
        p.setEstado(1);

        return personasRepository.save(p);
    }
	 @Transactional(readOnly = true)
	 public Optional<PersonaDetalleResponse> obtenerDetalle(Integer codper) {
	
	     Optional<Persona> personaOpt = personasRepository.findById(codper);
	
	     if (personaOpt.isEmpty()) {
	         return Optional.empty();
	     }
	
	     Persona persona = personaOpt.get();
	     PersonaDetalleResponse respuesta = new PersonaDetalleResponse();
	
	     respuesta.setCodper(persona.getCodper());
	     respuesta.setNombre(persona.getNombre());
	     respuesta.setAp(persona.getAp());
	     respuesta.setAm(persona.getAm());
	     respuesta.setGenero(persona.getGenero());
	     respuesta.setEstado(persona.getEstado());
	     respuesta.setTipoper(persona.getTipoper());
	     respuesta.setFoto(persona.getFoto());
	
	     datosRepository.findByCodper(codper)
	             .ifPresent(dato ->
	                     respuesta.setCi(dato.getCi())
	             );
	     respuesta.setTelefonos(
	             telefonosRepository.findByCodper(codper)
	                     .stream()
	                     .map(Telefono::getNumero)
	                     .toList()
	     );
	
	     Optional<Usuario> usuarioOpt = usuariosRepository.findByCodper(codper);
	
	     if (usuarioOpt.isPresent()) {
	
	         Usuario usuario = usuarioOpt.get();
	         respuesta.setTieneAcceso(true);
	         respuesta.setLogin(usuario.getLogin());
	         respuesta.setEstadoUsuario(usuario.getEstado());
	
	     } else {
	
	         respuesta.setTieneAcceso(false);
	         respuesta.setLogin(null);
	         respuesta.setEstadoUsuario(null);
	     }
	
	     return Optional.of(respuesta);
	 } 
	 
	@Transactional
	public Persona modificarFoto(
	        Integer codper,
	        MultipartFile archivo) throws IOException {
	    String nombreArchivo = fotoService.guardar(archivo);
	
	    return actualizarFoto(codper, nombreArchivo);
	}
	
	@Transactional
	public Persona actualizarFoto(Integer codper, String nombreArchivo) {
	 Optional<Persona> existente = personasRepository.findById(codper);

	 if (existente.isEmpty()) {
	     return null;
	 }

	 Persona persona = existente.get();
	 String fotoAnterior = persona.getFoto();

	 persona.setFoto(nombreArchivo);
	 Persona guardada = personasRepository.save(persona);

	 if (fotoAnterior != null && !fotoAnterior.equals(nombreArchivo)) {
	     fotoService.eliminar(fotoAnterior);
	 }

	 return guardada;
	}


    /**
     * M2: valida y normaliza los datos antes de guardar (modifica el request con los valores limpios).
     * @param codperActual null al adicionar; el código de la persona al modificar
     */
    private void validar(PersonaRequest r, Integer codperActual) {

        r.setNombre(Validaciones.obligatorio(r.getNombre(), "Nombre", 60));
        r.setAp(Validaciones.opcional(r.getAp(), "Apellido paterno", 40));
        r.setAm(Validaciones.opcional(r.getAm(), "Apellido materno", 40));
        r.setGenero(Validaciones.genero(r.getGenero(), true));
        r.setTipoper(Validaciones.tipoPersona(r.getTipoper()));
        
        if (r.getAp() == null && r.getAm() == null) {
            throw new IllegalArgumentException(
                    "Debe ingresar al menos un apellido (paterno o materno).");
        }

        if (r.getCi() != null) {
            if (r.getCi() <= 0) {
                throw new IllegalArgumentException("La cédula de identidad no es válida.");
            }
            Optional<Dato> otro = datosRepository.findById(r.getCi());
            if (otro.isPresent() && !otro.get().getCodper().equals(codperActual)) {
                throw new IllegalArgumentException(
                        "Ya existe una persona registrada con esa cédula de identidad.");
            }
        }

        // limpiar vacíos y repetidos (la PK de TELEFONOS es persona + número)
        java.util.LinkedHashSet<String> numeros = new java.util.LinkedHashSet<>();
        if (r.getTelefonos() != null) {
            for (String n : r.getTelefonos()) {
                String limpio = Validaciones.opcional(n, "Teléfono", 20);
                if (limpio != null) {
                    numeros.add(limpio);
                }
            }
        }
        if (numeros.isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar al menos un teléfono.");
        }
        r.setTelefonos(new java.util.ArrayList<>(numeros));
    }
}
