package com.proyecto.biblioteca.service;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.proyecto.biblioteca.dto.TextoAutorRequest;
import com.proyecto.biblioteca.dto.TextoAutorResponse;
import com.proyecto.biblioteca.dto.TextoRequest;
import com.proyecto.biblioteca.dto.TextoResponse;
import com.proyecto.biblioteca.model.Area;
import com.proyecto.biblioteca.model.Autor;
import com.proyecto.biblioteca.model.Editorial;
import com.proyecto.biblioteca.model.Escribe;
import com.proyecto.biblioteca.model.Texto;
import com.proyecto.biblioteca.model.TipoTex;
import com.proyecto.biblioteca.model.TipoTexId;
import com.proyecto.biblioteca.repository.AreasRepository;
import com.proyecto.biblioteca.repository.AutoresRepository;
import com.proyecto.biblioteca.repository.EditorialesRepository;
import com.proyecto.biblioteca.repository.EscribeRepository;
import com.proyecto.biblioteca.repository.TextosRepository;
import com.proyecto.biblioteca.repository.TipoTexRepository;
import com.proyecto.biblioteca.repository.TiposRepository;

/**
 * B-10. GESTION TEXTOS
 * B-10.1. ADICIONAR NUEVO TEXTO
 * B-10.2. MODIFICAR DATOS DE TEXTOS
 * B-10.3. ELIMINAR DATOS DEL TEXTO
 * B-10.4. HABILITAR TEXTOS ELIMINADOS
 */
@Service
public class TextosService {

    private final TextosRepository textosRepository;
    private final TipoTexRepository tipoTexRepository;
    private final EscribeRepository escribeRepository;
    private final AreasRepository areasRepository;
    private final EditorialesRepository editorialesRepository;
    private final AutoresRepository autoresRepository;
    private final DocumentoService documentoService;
    private final TiposRepository tiposRepository;
    private final JdbcTemplate jdbc;

    public TextosService(
            TextosRepository textosRepository,
            TipoTexRepository tipoTexRepository,
            EscribeRepository escribeRepository,
            AreasRepository areasRepository,
            EditorialesRepository editorialesRepository,
            AutoresRepository autoresRepository,
            DocumentoService documentoService,
            TiposRepository tiposRepository,
            JdbcTemplate jdbc) {

        this.tiposRepository = tiposRepository;
        this.jdbc = jdbc;
        this.textosRepository = textosRepository;
        this.tipoTexRepository = tipoTexRepository;
        this.escribeRepository = escribeRepository;
        this.areasRepository = areasRepository;
        this.editorialesRepository = editorialesRepository;
        this.autoresRepository = autoresRepository;
        this.documentoService = documentoService;
    }

    // ==========================================
    // LISTAR / BUSCAR
    // ==========================================
    public List<TextoResponse> buscar(
            String filtro,
            Integer coda,
            Integer code,
            Integer codtipo,
            String estadoFiltro) {

        List<Texto> textos = textosRepository.buscar(
                filtro == null ? "" : filtro,
                coda,
                code,
                codtipo,
                mapearEstado(estadoFiltro));

        return textos.stream()
                .map(this::mapearRespuesta)
                .toList();
    }

    // ==========================================
    // B-10.1 ADICIONAR NUEVO TEXTO
    // ==========================================
    @Transactional
    public TextoResponse registrar(TextoRequest request) {

        Texto texto = new Texto();
        aplicarCambios(texto, request, null);
        texto.setEstado(1);

        Texto guardado = textosRepository.save(texto);

        guardarTipoTex(guardado.getCodt(), request);
        guardarAutores(guardado.getCodt(), request);

        return mapearRespuesta(guardado);
    }

    // ==========================================
    // B-10.2 MODIFICAR DATOS DE TEXTOS
    // ==========================================
    @Transactional
    public TextoResponse modificar(Integer codt, TextoRequest request) {

        Optional<Texto> existente = textosRepository.findById(codt);

        if (existente.isEmpty()) {
            return null;
        }

        Texto texto = existente.get();
        aplicarCambios(texto, request, codt);

        Texto modificado = textosRepository.save(texto);

        // TIPOTEX y ESCRIBEN se reconstruyen desde cero en cada modificación
        tipoTexRepository.deleteByIdCodt(codt);
        escribeRepository.deleteByIdCodt(codt);

        guardarTipoTex(codt, request);
        guardarAutores(codt, request);

        return mapearRespuesta(modificado);
    }

    // ==========================================
    // B-10.3 / B-10.4
    // ==========================================
    @Transactional
    public TextoResponse eliminar(Integer codt) {
        return cambiarEstado(codt, 0);
    }

    @Transactional
    public TextoResponse habilitar(Integer codt) {
        return cambiarEstado(codt, 1);
    }

    private TextoResponse cambiarEstado(Integer codt, int estado) {

        Optional<Texto> existente = textosRepository.findById(codt);

        if (existente.isEmpty()) {
            return null;
        }

        Texto texto = existente.get();
        texto.setEstado(estado);

        return mapearRespuesta(textosRepository.save(texto));
    }

    // ==========================================
    // SUBIR DOCUMENTO DIGITAL (Tipo con SW = 1)
    // ==========================================
    @Transactional
    public String subirDocumento(Integer codt, Integer codtipo, MultipartFile archivo) throws IOException {

        Optional<Texto> texto = textosRepository.findById(codt);

        if (texto.isEmpty()) {
            return null;
        }

        String nombreArchivo = documentoService.guardar(archivo);

        TipoTexId id = new TipoTexId(codt, codtipo);
        TipoTex tipoTex = tipoTexRepository.findById(id).orElseGet(() -> {
            TipoTex nuevo = new TipoTex();
            nuevo.setId(id);
            return nuevo;
        });

        String documentoAnterior = tipoTex.getDocumento();

        tipoTex.setDocumento(nombreArchivo);
        tipoTexRepository.save(tipoTex);

        documentoService.eliminar(documentoAnterior);
        return nombreArchivo;
    }

    // ==========================================
    // UTILIDADES
    // ==========================================

    /** @param codtActual null al adicionar; el codigo del texto al modificar (para la unicidad del ISBN) */
    private void aplicarCambios(Texto texto, TextoRequest request, Integer codtActual) {

        texto.setTitulo(Validaciones.obligatorio(request.getTitulo(), "Título", 150));
        texto.setResumen(Validaciones.opcional(request.getResumen(), "Resumen", 1000));

        // CORRECCION 4a: ISBN con formato valido y sin repetirse (TEXTOS.ISBN VARCHAR(20))
        String isbn = Validaciones.obligatorio(request.getIsbn(), "ISBN", 20);
        if (!isbn.matches("[0-9A-Za-z-]+")) {
            throw new IllegalArgumentException(
                    "El ISBN solo puede contener letras, números y guiones.");
        }
        Integer repetidos = (codtActual == null)
                ? jdbc.queryForObject("SELECT COUNT(*) FROM TEXTOS WHERE UPPER(ISBN) = UPPER(?)",
                        Integer.class, isbn)
                : jdbc.queryForObject("SELECT COUNT(*) FROM TEXTOS WHERE UPPER(ISBN) = UPPER(?) AND CODT <> ?",
                        Integer.class, isbn, codtActual);
        if (repetidos != null && repetidos > 0) {
            throw new IllegalArgumentException("Ya existe un texto registrado con ese ISBN.");
        }
        texto.setIsbn(isbn);

        // CORRECCION 4b: Area, Editorial y Tipo deben existir y estar activos
        if (request.getCoda() == null || request.getCode() == null) {
            throw new IllegalArgumentException("Debe seleccionar el Área y la Editorial.");
        }
        if (request.getCodtipo() == null) {
            throw new IllegalArgumentException("Seleccione el Tipo del texto.");
        }
        if (!areasRepository.findById(request.getCoda())
                .map(x -> Integer.valueOf(1).equals(x.getEstado())).orElse(false)) {
            throw new IllegalArgumentException("El Área seleccionada no existe o está dada de baja.");
        }
        if (!editorialesRepository.findById(request.getCode())
                .map(x -> Integer.valueOf(1).equals(x.getEstado())).orElse(false)) {
            throw new IllegalArgumentException("La Editorial seleccionada no existe o está dada de baja.");
        }
        if (!tiposRepository.findById(request.getCodtipo())
                .map(x -> Integer.valueOf(1).equals(x.getEstado())).orElse(false)) {
            throw new IllegalArgumentException("El Tipo seleccionado no existe o está dado de baja.");
        }

        // CORRECCION 4c: edicion entera positiva (opcional)
        if (request.getEdicion() != null && request.getEdicion() <= 0) {
            throw new IllegalArgumentException("La edición debe ser un número mayor a cero.");
        }

        texto.setEdicion(request.getEdicion());
        texto.setCoda(request.getCoda());
        texto.setCode(request.getCode());

        // CORRECCION 4d: fecha valida y no futura
        if (request.getFechaPub() != null && !request.getFechaPub().isBlank()) {
            LocalDate fecha;
            try {
                fecha = LocalDate.parse(request.getFechaPub());
            } catch (java.time.format.DateTimeParseException ex) {
                throw new IllegalArgumentException("La fecha de publicación no es válida.");
            }
            if (fecha.isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("La fecha de publicación no puede ser futura.");
            }
            texto.setFechaPub(fecha);
        } else {
            texto.setFechaPub(null);
        }
    }

    private void guardarTipoTex(Integer codt, TextoRequest request) {

        if (request.getCodtipo() == null) {
            return;
        }

        TipoTex tipoTex = new TipoTex();
        tipoTex.setId(new TipoTexId(codt, request.getCodtipo()));
        // CORRECCION 4e: solo los tipos con SW = 1 (documento digital) conservan un nombre de documento;
        // para SW = 0 (texto fisico) se descarta lo que envie el cliente. El archivo se sube aparte
        // (subirDocumento), por eso aqui no se exige que ya exista.
        Integer sw = tiposRepository.findById(request.getCodtipo()).map(x -> x.getSw()).orElse(0);
        String documento = null;
        if (sw != null && sw == 1) {
            documento = Validaciones.opcional(request.getDocumento(), "Documento", 200);
        }
        tipoTex.setDocumento(documento);

        tipoTexRepository.save(tipoTex);
    }

    private void guardarAutores(Integer codt, TextoRequest request) {

        if (request.getAutores() == null) {
            return;
        }

        for (TextoAutorRequest autorRequest : request.getAutores()) {

            if (autorRequest.getCoda() == null || autorRequest.getCoda() == 0) {
                continue;
            }

            escribeRepository.save(new Escribe(autorRequest.getCoda(), codt));
        }
    }

    private TextoResponse mapearRespuesta(Texto texto) {

        TextoResponse respuesta = new TextoResponse();

        respuesta.setCodt(texto.getCodt());
        respuesta.setTitulo(texto.getTitulo());
        respuesta.setResumen(texto.getResumen());
        respuesta.setIsbn(texto.getIsbn());
        respuesta.setEdicion(texto.getEdicion());
        respuesta.setFechaPub(
                texto.getFechaPub() != null ? texto.getFechaPub().toString() : null);
        respuesta.setCoda(texto.getCoda());
        respuesta.setCode(texto.getCode());
        respuesta.setEstado(texto.getEstado());

        areasRepository.findById(texto.getCoda())
                .map(Area::getNombre)
                .ifPresent(respuesta::setNombreArea);

        editorialesRepository.findById(texto.getCode())
                .map(Editorial::getNombre)
                .ifPresent(respuesta::setNombreEditorial);

        Optional<TipoTex> tipoTex = tipoTexRepository.findFirstByIdCodt(texto.getCodt());

        tipoTex.ifPresent(tt -> {
            respuesta.setCodtipo(tt.getId().getCodtipo());
            respuesta.setDocumento(tt.getDocumento());
            respuesta.setTipoTexto(tt.getDocumento() != null && !tt.getDocumento().isBlank() ? "D" : "I");
        });

        if (tipoTex.isEmpty()) {
            respuesta.setTipoTexto("I");
        }

        List<TextoAutorResponse> autores = escribeRepository.findByIdCodt(texto.getCodt())
                .stream()
                .map(escribe -> {
                    String nombreAutor = autoresRepository.findById(escribe.getId().getCoda())
                            .map(this::nombreCompletoAutor)
                            .orElse(null);
                    return new TextoAutorResponse(escribe.getId().getCoda(), nombreAutor);
                })
                .toList();

        respuesta.setAutores(autores);

        return respuesta;
    }

    private String nombreCompletoAutor(Autor autor) {
        StringBuilder sb = new StringBuilder(autor.getNombre());
        if (autor.getAp() != null) sb.append(" ").append(autor.getAp());
        if (autor.getAm() != null) sb.append(" ").append(autor.getAm());
        return sb.toString();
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
