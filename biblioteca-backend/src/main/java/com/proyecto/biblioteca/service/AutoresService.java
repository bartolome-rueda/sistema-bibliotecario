package com.proyecto.biblioteca.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.Autor;
import com.proyecto.biblioteca.repository.AutoresRepository;

/**
 * B-9. GESTION AUTORES
 */
@Service
public class AutoresService {

	private final Validaciones validaciones;
	private final AutoresRepository autoresRepository;

	public AutoresService(AutoresRepository autoresRepository, Validaciones validaciones) {
		this.validaciones = validaciones;
		this.autoresRepository = autoresRepository;
	}

	public List<Autor> buscar(String filtro, String estadoFiltro) {
		return autoresRepository.buscar(filtro == null ? "" : filtro, mapearEstado(estadoFiltro));
	}

	@Transactional
	public Autor registrar(Autor autor) {
		normalizar(autor);
		validaciones.autorUnico(null, autor.getNombre(), autor.getAp(), autor.getAm());
		autor.setEstado(1);
		return autoresRepository.save(autor);
	}

	@Transactional
	public Autor modificar(Integer coda, Autor cambios) {

		Optional<Autor> existente = autoresRepository.findById(coda);

		if (existente.isEmpty()) {
			return null;
		}

		normalizar(cambios);
		validaciones.autorUnico(coda, cambios.getNombre(), cambios.getAp(), cambios.getAm());

		Autor autor = existente.get();
		autor.setNombre(cambios.getNombre());
		autor.setAp(cambios.getAp());
		autor.setAm(cambios.getAm());
		autor.setGenero(cambios.getGenero());

		return autoresRepository.save(autor);
	}

    /** M2: limpia y valida los datos del autor (longitudes de AUTORES). */
    private void normalizar(Autor a) {
        a.setNombre(Validaciones.obligatorio(a.getNombre(), "Nombre", 60));
        a.setAp(Validaciones.opcional(a.getAp(), "Apellido paterno", 40));
        a.setAm(Validaciones.opcional(a.getAm(), "Apellido materno", 40));

        if (a.getAp() == null && a.getAm() == null) {
            throw new IllegalArgumentException(
                    "Debe ingresar al menos un apellido (paterno o materno).");
        }

        a.setGenero(Validaciones.genero(a.getGenero(), true));
    }

	@Transactional
	public Autor eliminar(Integer coda) {
		return cambiarEstado(coda, 0);
	}

	@Transactional
	public Autor habilitar(Integer coda) {
		return cambiarEstado(coda, 1);
	}

	private Autor cambiarEstado(Integer coda, int estado) {

		Optional<Autor> existente = autoresRepository.findById(coda);

		if (existente.isEmpty()) {
			return null;
		}

		Autor autor = existente.get();
		autor.setEstado(estado);

		return autoresRepository.save(autor);
	}

	private Integer mapearEstado(String estadoFiltro) {

		if (estadoFiltro == null) {
			return null;
		}

		return switch (estadoFiltro) {
		case "activos" -> 1;
		case "bajas" -> 0;
		default -> null;
		};
	}
}
