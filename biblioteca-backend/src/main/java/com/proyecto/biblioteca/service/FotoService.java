package com.proyecto.biblioteca.service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FotoService {

    private final Path carpetaFotos = Paths.get("uploads/fotos").toAbsolutePath().normalize();

    public FotoService() throws IOException {
        Files.createDirectories(carpetaFotos);
    }

    /**
     * Guarda la foto con nombre UUID (sin guiones) + extensión.
     * PERSONAS.FOTO es VARCHAR(40): 32 + ".webp" = 37 caracteres.
     * Solo se aceptan png, jpg, gif y webp, comprobando también el contenido real del archivo.
     */
    public String guardar(MultipartFile archivo) throws IOException {

        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe seleccionar una imagen.");
        }

        byte[] cabecera = leerCabecera(archivo);
        String extension = extensionPorContenido(cabecera);

        if (extension == null) {
            throw new IllegalArgumentException(
                    "La imagen debe ser PNG, JPG, GIF o WEBP.");
        }

        String nombreArchivo = UUID.randomUUID().toString().replace("-", "") + extension;
        Path destino = carpetaFotos.resolve(nombreArchivo).normalize();

        if (!destino.getParent().equals(carpetaFotos)) {
            throw new IOException("Ruta de archivo no válida.");
        }

        try (InputStream in = archivo.getInputStream()) {
            Files.copy(in, destino);
        }

        return nombreArchivo;
    }

    private byte[] leerCabecera(MultipartFile archivo) throws IOException {
        try (InputStream in = archivo.getInputStream()) {
            return in.readNBytes(12);
        }
    }

    /** Detecta el formato por los primeros bytes; devuelve null si no es una imagen permitida. */
    private String extensionPorContenido(byte[] b) {
        if (b.length >= 8 && (b[0] & 0xFF) == 0x89 && b[1] == 'P' && b[2] == 'N' && b[3] == 'G') {
            return ".png";
        }
        if (b.length >= 3 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xD8 && (b[2] & 0xFF) == 0xFF) {
            return ".jpg";
        }
        if (b.length >= 6 && b[0] == 'G' && b[1] == 'I' && b[2] == 'F' && b[3] == '8') {
            return ".gif";
        }
        if (b.length >= 12 && Arrays.equals(Arrays.copyOfRange(b, 0, 4), new byte[] {'R', 'I', 'F', 'F'})
                && Arrays.equals(Arrays.copyOfRange(b, 8, 12), new byte[] {'W', 'E', 'B', 'P'})) {
            return ".webp";
        }
        return null;
    }

    /** Borra una foto anterior del disco. Nunca lanza error. */
    public void eliminar(String nombreArchivo) {

        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            return;
        }

        try {
            Path archivo = carpetaFotos.resolve(nombreArchivo).normalize();

            if (archivo.getParent().equals(carpetaFotos)) {
                Files.deleteIfExists(archivo);
            }
        } catch (IOException ignorado) {
            // un archivo que no se pudo borrar no debe romper el guardado
        }
    }
}
