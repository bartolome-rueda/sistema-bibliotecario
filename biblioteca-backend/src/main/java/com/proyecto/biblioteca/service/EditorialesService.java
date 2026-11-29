package com.proyecto.biblioteca.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.model.Editorial;
import com.proyecto.biblioteca.repository.EditorialesRepository;

/**
 * B-7. GESTION EDITORIALES
 */
@Service
public class EditorialesService {

    private final Validaciones validaciones;
    private final EditorialesRepository editorialesRepository;

    public EditorialesService(EditorialesRepository editorialesRepository,
            Validaciones validaciones) {
        this.validaciones = validaciones;
        this.editorialesRepository = editorialesRepository;
    }

    public List<Editorial> buscar(String filtro, String estadoFiltro) {
        return editorialesRepository.buscar(
                filtro == null ? "" : filtro,
                mapearEstado(estadoFiltro));
    }

    @Transactional
    public Editorial registrar(Editorial area) {
        area.setNombre(Validaciones.obligatorio(area.getNombre(), "Nombre", 40));
        validaciones.nombreUnico("EDITORIALES", "CODE", null, area.getNombre(), "editorial");
        area.setEstado(1);
        return editorialesRepository.save(area);
    }

    @Transactional
    public Editorial modificar(Integer code, Editorial cambios) {

        Optional<Editorial> existente = editorialesRepository.findById(code);

        if (existente.isEmpty()) {
            return null;
        }

        String nombre = Validaciones.obligatorio(cambios.getNombre(), "Nombre", 40);
        validaciones.nombreUnico("EDITORIALES", "CODE", code, nombre, "editorial");

        Editorial area = existente.get();
        area.setNombre(nombre);

        return editorialesRepository.save(area);
    }

    @Transactional
    public Editorial eliminar(Integer code) {
        return cambiarEstado(code, 0);
    }

    @Transactional
    public Editorial habilitar(Integer code) {
        return cambiarEstado(code, 1);
    }

    private Editorial cambiarEstado(Integer code, int estado) {

        Optional<Editorial> existente = editorialesRepository.findById(code);

        if (existente.isEmpty()) {
            return null;
        }

        Editorial area = existente.get();
        area.setEstado(estado);

        return editorialesRepository.save(area);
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
