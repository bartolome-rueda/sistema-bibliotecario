package com.proyecto.biblioteca.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.Tipo;
import com.proyecto.biblioteca.repository.TiposRepository;

/**
 * B-8. GESTION DE TIPOS
 */
@Service
public class TiposService {

    private final Validaciones validaciones;
    private final TiposRepository tiposRepository;

    public TiposService(TiposRepository tiposRepository,
            Validaciones validaciones) {
        this.validaciones = validaciones;
        this.tiposRepository = tiposRepository;
    }

    public List<Tipo> buscar(String filtro, String estadoFiltro) {
        return tiposRepository.buscar(
                filtro == null ? "" : filtro,
                mapearEstado(estadoFiltro));
    }

    @Transactional
    public Tipo registrar(Tipo tipo) {
        tipo.setNombre(Validaciones.obligatorio(tipo.getNombre(), "Nombre", 40));
        validaciones.nombreUnico("TIPOS", "CODTIPO", null, tipo.getNombre(), "tipo");
        tipo.setEstado(1);
        if (tipo.getSw() == null) {
            tipo.setSw(0);
        }
        return tiposRepository.save(tipo);
    }

    @Transactional
    public Tipo modificar(Integer codtipo, Tipo cambios) {

        Optional<Tipo> existente = tiposRepository.findById(codtipo);

        if (existente.isEmpty()) {
            return null;
        }

        String nombre = Validaciones.obligatorio(cambios.getNombre(), "Nombre", 40);
        validaciones.nombreUnico("TIPOS", "CODTIPO", codtipo, nombre, "tipo");

        Tipo tipo = existente.get();
        tipo.setNombre(nombre);
        if (cambios.getSw() != null) {
            if (cambios.getSw() != 0 && cambios.getSw() != 1) {
                throw new IllegalArgumentException("El campo «lleva documento» debe ser 0 o 1.");
            }
            tipo.setSw(cambios.getSw());
        }

        return tiposRepository.save(tipo);
    }

    @Transactional
    public Tipo eliminar(Integer codtipo) {
        return cambiarEstado(codtipo, 0);
    }

    @Transactional
    public Tipo habilitar(Integer codtipo) {
        return cambiarEstado(codtipo, 1);
    }

    private Tipo cambiarEstado(Integer codtipo, int estado) {

        Optional<Tipo> existente = tiposRepository.findById(codtipo);

        if (existente.isEmpty()) {
            return null;
        }

        Tipo tipo = existente.get();
        tipo.setEstado(estado);

        return tiposRepository.save(tipo);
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
