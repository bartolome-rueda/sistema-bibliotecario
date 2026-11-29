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

/**
 * B-11. GESTION DE EJEMPLARES
 * B-11.1. ADICIONAR NUEVO EJEMPLAR
 * B-11.2. MODIFICAR DATOS DE EJEMPLAR
 * B-11.3. ELIMINAR DATOS DEL EJEMPLAR
 * B-11.4. HABILITAR EJEMPLARES ELIMINADOS
 */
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

    // ==========================================
    // B-11.1 ADICIONAR NUEVO EJEMPLAR
    // ==========================================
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

    // ==========================================
    // B-11.2 MODIFICAR DATOS DE EJEMPLAR
    // (CODINV es la PK: "modificar" es borrar + crear de nuevo)
    // ==========================================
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

        // A3: el número se "renombra" borrando y creando la fila; con historial no es posible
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

    // ==========================================
    // B-11.3 ELIMINAR DATOS DEL EJEMPLAR
    // ==========================================
    @Transactional
    public Ejemplar eliminar(Integer codinv) {

        Optional<Ejemplar> existente = ejemplaresRepository.findById(codinv);

        if (existente.isEmpty()) {
            return null;
        }

        Ejemplar ejemplar = existente.get();

        // A3: un ejemplar prestado (DISPONIBLE = 0) no se puede dar de baja
        if (ejemplar.getDisponible() != null && ejemplar.getDisponible() == 0) {
            throw new IllegalArgumentException(
                    "El ejemplar está prestado: no se puede eliminar hasta que sea devuelto.");
        }

        ejemplar.setEstado(0);
        ejemplar.setPerAnula(usuarioConectado());

        return ejemplaresRepository.save(ejemplar);
    }

    // ==========================================
    // B-11.4 HABILITAR EJEMPLARES ELIMINADOS
    // ==========================================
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

    /** CORRECCION 3: el numero de inventario es la PK (INTEGER): obligatorio y positivo. */
    private void validarCodinv(Integer codinv) {
        if (codinv == null || codinv <= 0) {
            throw new IllegalArgumentException(
                    "El número de inventario es obligatorio y debe ser un número entero mayor a cero.");
        }
    }

    /** CORRECCION 3: el ejemplar debe pertenecer a un texto existente y activo. */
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

    /** LOGIN del usuario autenticado (lo dejó JwtFilter en el contexto de seguridad). */
    private String usuarioConectado() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }
}
