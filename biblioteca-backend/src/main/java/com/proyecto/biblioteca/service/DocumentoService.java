package com.proyecto.biblioteca.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class DocumentoService {

    private static final List<String> EXTENSIONES_PERMITIDAS =
            List.of(".pdf", ".doc", ".docx", ".epub");

    private final Path carpetaDocumentos =
            Paths.get("uploads/documentos").toAbsolutePath().normalize();

    public DocumentoService() throws IOException {
        Files.createDirectories(carpetaDocumentos);
    }

    public String guardar(MultipartFile archivo) throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe seleccionar un documento.");
        }

        String nombreOriginal = archivo.getOriginalFilename();

        String extension = "";

        if (nombreOriginal != null &&
            nombreOriginal.lastIndexOf('.') >= 0) {

            extension = nombreOriginal.substring(
                    nombreOriginal.lastIndexOf('.'))
                    .toLowerCase();
        }

        if (!EXTENSIONES_PERMITIDAS.contains(extension)) {
            throw new IllegalArgumentException(
                    "El documento debe ser PDF, DOC, DOCX o EPUB.");
        }

        if (!contenidoCoincide(archivo, extension)) {
            throw new IllegalArgumentException(
                    "El archivo no es un " + extension.substring(1).toUpperCase()
                  + " válido (su contenido no coincide con la extensión).");
        }

        String nombreArchivo = UUID.randomUUID().toString() + extension;
        Path destino = carpetaDocumentos.resolve(nombreArchivo).normalize();

        if (!destino.getParent().equals(carpetaDocumentos)) {
            throw new IOException("Ruta de archivo no válida.");
        }

        Files.copy(
                archivo.getInputStream(),
                destino
        );

        return nombreArchivo;
    }
    public boolean existe(String nombreArchivo) {

        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            return false;
        }

        Path archivo = carpetaDocumentos.resolve(nombreArchivo).normalize();
        return archivo.getParent() != null
                && archivo.getParent().equals(carpetaDocumentos)
                && Files.isRegularFile(archivo);
    }

    private boolean contenidoCoincide(MultipartFile archivo, String extension) throws IOException {

        byte[] b;
        try (java.io.InputStream in = archivo.getInputStream()) {
            b = in.readNBytes(4);
        }
        if (b.length < 4) {
            return false;
        }

        return switch (extension) {
            case ".pdf" -> b[0] == '%' && b[1] == 'P' && b[2] == 'D' && b[3] == 'F';
            case ".doc" -> (b[0] & 0xFF) == 0xD0 && (b[1] & 0xFF) == 0xCF
                        && (b[2] & 0xFF) == 0x11 && (b[3] & 0xFF) == 0xE0;
            case ".docx", ".epub" -> b[0] == 'P' && b[1] == 'K' && b[2] == 3 && b[3] == 4;
            default -> false;
        };
    }

    public void eliminar(String nombreArchivo) {

        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            return;
        }

        try {
            Path archivo = carpetaDocumentos.resolve(nombreArchivo).normalize();

            if (archivo.getParent().equals(carpetaDocumentos)) {
                Files.deleteIfExists(archivo);
            }
        } catch (IOException ignorado) {
            // un archivo que no se pudo borrar no debe romper el guardado
        }
    }
}
