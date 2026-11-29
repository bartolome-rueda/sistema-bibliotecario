package com.proyecto.biblioteca.service;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.proyecto.biblioteca.dto.EjemplarRequest;
import com.proyecto.biblioteca.model.Ejemplar;
import com.proyecto.biblioteca.repository.EjemplaresRepository;

@Service
public class EjemplaresService {

    private final EjemplaresRepository ejemplaresRepository;

    private final JdbcTemplate jdbc;

    public EjemplaresService(EjemplaresRepository ejemplaresRepository, JdbcTemplate jdbc) {
        this.ejemplaresRepository = ejemplaresRepository;
        this.jdbc = jdbc;
    }

    public List<Ejemplar> listarPorTexto(Integer codt, String estadoFiltro) {

        Integer estado = "bajas".equals(estadoFiltro) ? 0 : 1;

        return ejemplaresRepository.findByCodtAndEstadoOrderByCodinv(codt, estado);
    }


    @Transactional
    public Ejemplar registrar(EjemplarRequest request) {

        validarCodinv(request.getCodinv());
        validarTextoActivo(request.getCodt());

        if (ejemplaresRepository.existsById(request.getCodinv())) {
            throw new IllegalArgumentException(
                    "Ya existe un ejemplar con ese número de inventario.");
        }

        Ejemplar ejemplar = new Ejemplar();
        ejemplar.setCodinv(request.getCodinv());
        ejemplar.setCodt(request.getCodt());
        ejemplar.setDisponible(1);
        ejemplar.setEstado(1);
        ejemplar.setPerResp(usuarioConectado());

        return ejemplaresRepository.save(ejemplar);
    }


    @Transactional
    public Ejemplar modificar(Integer codinvAnterior, Integer codinvNuevo) {

        validarCodinv(codinvNuevo);

        Optional<Ejemplar> existente = ejemplaresRepository.findById(codinvAnterior);

        if (existente.isEmpty()) {
            return null;
        }

        if (!codinvAnterior.equals(codinvNuevo)
                && ejemplaresRepository.existsById(codinvNuevo)) {
            throw new IllegalArgumentException(
                    "Ya existe un ejemplar con ese número de inventario.");
        }

        Ejemplar anterior = existente.get();

        if (codinvAnterior.equals(codinvNuevo)) {
            return anterior;
        }

        Integer historial = jdbc.queryForObject(
                "SELECT (SELECT COUNT(*) FROM DPRESTAMO WHERE CODINV = ?) "
              + "+ (SELECT COUNT(*) FROM DDEVOL WHERE CODINV = ?)",
                Integer.class, codinvAnterior, codinvAnterior);
        if (historial != null && historial > 0) {
            throw new IllegalArgumentException(
                    "El ejemplar tiene préstamos registrados: no se puede cambiar su número de inventario.");
        }

        Ejemplar nuevo = new Ejemplar();
        nuevo.setCodinv(codinvNuevo);
        nuevo.setCodt(anterior.getCodt());
        nuevo.setDisponible(anterior.getDisponible());
        nuevo.setEstado(anterior.getEstado());
        nuevo.setPerResp(anterior.getPerResp());
        nuevo.setPerAnula(anterior.getPerAnula());

        Ejemplar guardado = ejemplaresRepository.save(nuevo);

        ejemplaresRepository.delete(anterior);

        return guardado;
    }

    @Transactional
    public Ejemplar eliminar(Integer codinv) {

        Optional<Ejemplar> existente = ejemplaresRepository.findById(codinv);

        if (existente.isEmpty()) {
            return null;
        }

        Ejemplar ejemplar = existente.get();

        if (ejemplar.getDisponible() != null && ejemplar.getDisponible() == 0) {
            throw new IllegalArgumentException(
                    "El ejemplar está prestado: no se puede eliminar hasta que sea devuelto.");
        }

        ejemplar.setEstado(0);
        ejemplar.setPerAnula(usuarioConectado());

        return ejemplaresRepository.save(ejemplar);
    }

    @Transactional
    public Ejemplar habilitar(Integer codinv) {

        Optional<Ejemplar> existente = ejemplaresRepository.findById(codinv);

        if (existente.isEmpty()) {
            return null;
        }

        Ejemplar ejemplar = existente.get();
        ejemplar.setEstado(1);
        ejemplar.setPerAnula(null);

        return ejemplaresRepository.save(ejemplar);
    }

    private void validarCodinv(Integer codinv) {
        if (codinv == null || codinv <= 0) {
            throw new IllegalArgumentException(
                    "El número de inventario es obligatorio y debe ser un número entero mayor a cero.");
        }
    }

    private void validarTextoActivo(Integer codt) {
        if (codt == null) {
            throw new IllegalArgumentException("Seleccione el texto del ejemplar.");
        }
        Integer activo = jdbc.queryForObject(
                "SELECT COUNT(*) FROM TEXTOS WHERE CODT = ? AND ESTADO = 1", Integer.class, codt);
        if (activo == null || activo == 0) {
            throw new IllegalArgumentException("El texto seleccionado no existe o está dado de baja.");
        }
    }

    private String usuarioConectado() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
