package com.proyecto.biblioteca.service;

import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.dto.UsuarioRequest;
import com.proyecto.biblioteca.model.Usuario;
import com.proyecto.biblioteca.model.Persona;
import com.proyecto.biblioteca.repository.PersonasRepository;
import com.proyecto.biblioteca.repository.UsuariosRepository;

@Service
public class UsuariosService {

    private final UsuariosRepository usuariosRepository;
    private final PasswordEncoder passwordEncoder;
    private final PersonasRepository personasRepository;

    public UsuariosService(
            UsuariosRepository usuariosRepository,
            PasswordEncoder passwordEncoder,
            PersonasRepository personasRepository) {

        this.usuariosRepository = usuariosRepository;
        this.passwordEncoder = passwordEncoder;
        this.personasRepository = personasRepository;
    }
    
    public Optional<Usuario> buscarPorLogin(String login) {

        return usuariosRepository.findByLogin(login);
    }

    @Transactional
    public Usuario adicionar(UsuarioRequest request) {

        String login = request.getLogin() == null ? "" : request.getLogin().trim();

        if (login.isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }

        if (login.length() > 15) {
            throw new IllegalArgumentException("El nombre de usuario no puede pasar de 15 caracteres.");
        }

        if (request.getPasswd() == null || request.getPasswd().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }

        if (usuariosRepository.existsByLoginIgnoreCase(login)) {
            throw new UsuarioDuplicadoException("Ya existe un usuario con ese nombre.");
        }

        if (usuariosRepository.findByCodper(request.getCodper()).isPresent()) {
            throw new UsuarioDuplicadoException("Esta persona ya tiene datos de acceso.");
        }

        Usuario usuario = new Usuario();

        usuario.setLogin(login);
        usuario.setPasswd(passwordEncoder.encode(request.getPasswd()));
        usuario.setEstado(1);
        usuario.setCodper(request.getCodper());

        return usuariosRepository.save(usuario);
    }
    @Transactional
    public Usuario modificar(
            String login,
            UsuarioRequest request) {

        Optional<Usuario> usuarioExistente =
                usuariosRepository.findById(login);

        if (usuarioExistente.isEmpty()) {
            return null;
        }

        Usuario usuario =
                usuarioExistente.get();

        if (request.getPasswd() != null &&
            !request.getPasswd().isBlank()) {

            usuario.setPasswd(
                    passwordEncoder.encode(
                            request.getPasswd()
                    )
            );
        }

        if (request.getEstado() != null) {
            usuario.setEstado(
                    request.getEstado()
            );
        }
        
        if (request.getCodper() != null) {
            usuario.setCodper(
                    request.getCodper()
            );
        }

        return usuariosRepository.save(usuario);
    }

    public Usuario autenticar(
            String login,
            String passwd) {

        Optional<Usuario> usuario =
                usuariosRepository.findByLogin(login);

        if (usuario.isEmpty()) {
            return null;
        }

        Usuario u = usuario.get();
        if (u.getEstado() == null ||
            u.getEstado() != 1) {

            throw new UsuarioInactivoException(
                    "El usuario está dado de baja"
            );
        }

        // A5: una persona dada de baja no puede conectarse aunque su usuario siga activo
        Optional<Persona> persona = personasRepository.findById(u.getCodper());
        if (persona.isEmpty() || persona.get().getEstado() == null
                || persona.get().getEstado() != 1) {
            throw new UsuarioInactivoException(
                    "La persona asociada está dada de baja"
            );
        }

        if (passwd == null ||
            !passwordEncoder.matches(
                    passwd,
                    u.getPasswd())) {

            return null;
        }

        return u;
    }

    public static class UsuarioInactivoException
            extends RuntimeException {

        private static final long serialVersionUID = 1L;
        public UsuarioInactivoException(
                String mensaje) {
            super(mensaje);
        }
    }
    public static class UsuarioDuplicadoException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public UsuarioDuplicadoException(String mensaje) {
            super(mensaje);
        }
    }
}