package com.proyecto.biblioteca.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.Area;
import com.proyecto.biblioteca.repository.AreasRepository;

/**
 * B-6. GESTION AREAS
 */
@Service
public class AreasService {

    private final Validaciones validaciones;
    private final AreasRepository areasRepository;

    public AreasService(AreasRepository areasRepository,
            Validaciones validaciones) {
        this.validaciones = validaciones;
        this.areasRepository = areasRepository;
    }

    public List<Area> buscar(String filtro, String estadoFiltro) {
        return areasRepository.buscar(
                filtro == null ? "" : filtro,
                mapearEstado(estadoFiltro));
    }

    @Transactional
    public Area registrar(Area area) {
        area.setNombre(Validaciones.obligatorio(area.getNombre(), "Nombre", 40));
        validaciones.nombreUnico("AREAS", "CODA", null, area.getNombre(), "área");
        area.setEstado(1);
        return areasRepository.save(area);
    }

    @Transactional
    public Area modificar(Integer coda, Area cambios) {

        Optional<Area> existente = areasRepository.findById(coda);

        if (existente.isEmpty()) {
            return null;
        }

        String nombre = Validaciones.obligatorio(cambios.getNombre(), "Nombre", 40);
        validaciones.nombreUnico("AREAS", "CODA", coda, nombre, "área");

        Area area = existente.get();
        area.setNombre(nombre);

        return areasRepository.save(area);
    }

    @Transactional
    public Area eliminar(Integer coda) {
        return cambiarEstado(coda, 0);
    }

    @Transactional
    public Area habilitar(Integer coda) {
        return cambiarEstado(coda, 1);
    }

    private Area cambiarEstado(Integer coda, int estado) {

        Optional<Area> existente = areasRepository.findById(coda);

        if (existente.isEmpty()) {
            return null;
        }

        Area area = existente.get();
        area.setEstado(estado);

        return areasRepository.save(area);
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
