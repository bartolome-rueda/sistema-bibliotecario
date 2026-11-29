package com.proyecto.biblioteca.config;

import java.util.Map;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.proyecto.biblioteca.service.ReglaNegocioException;
import com.proyecto.biblioteca.service.UsuariosService.UsuarioDuplicadoException;

@RestControllerAdvice
public class ManejoErrores {

    @ExceptionHandler(UsuarioDuplicadoException.class)
    public ResponseEntity<Map<String, String>> usuarioDuplicado(UsuarioDuplicadoException error) {
        return respuesta(HttpStatus.CONFLICT, error.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> datoInvalido(IllegalArgumentException error) {
        return respuesta(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> reglaDeNegocio(ReglaNegocioException error) {
        return respuesta(HttpStatus.BAD_REQUEST, error.getMessage());
    }

    // ---------- M4: errores de base de datos ----------
    // Una violación de restricción puede salir al guardar (DataIntegrityViolationException)
    // o al confirmar la transacción (TransactionSystemException / JpaSystemException).

    @ExceptionHandler({
            DataIntegrityViolationException.class,
            TransactionSystemException.class,
            JpaSystemException.class })
    public ResponseEntity<Map<String, String>> baseDeDatos(Exception error) {

        String detalle = detalle(error).toLowerCase();
        if (detalle.contains("foreign key") || detalle.contains("fk_")) {
            // Insertar con una referencia inexistente, o borrar algo que otros registros usan
            if (detalle.contains("still referenced") || detalle.contains("is referenced")) {
                return respuesta(HttpStatus.CONFLICT,
                        "No se puede completar la operación: el registro está en uso por otros datos.");
            }
            return respuesta(HttpStatus.CONFLICT,
                    "No se puede completar la operación: está relacionada con otros datos "
                  + "(por ejemplo, un registro con historial) o hace referencia a uno que no existe.");
        }
        if (detalle.contains("duplicate key") || detalle.contains("unique") || detalle.contains("pk_")) {
            return respuesta(HttpStatus.CONFLICT, "Ya existe un registro con esos datos.");
        }
        if (detalle.contains("value too long") || detalle.contains("varying(")) {
            return respuesta(HttpStatus.BAD_REQUEST, "Alguno de los datos excede la longitud permitida.");
        }
        if (detalle.contains("not-null") || detalle.contains("null value") || detalle.contains("not null")) {
            return respuesta(HttpStatus.BAD_REQUEST, "Falta un dato obligatorio.");
        }
        if (detalle.contains("check constraint") || detalle.contains("ck_")) {
            return respuesta(HttpStatus.BAD_REQUEST, "Alguno de los datos tiene un valor no permitido.");
        }
        return respuesta(HttpStatus.CONFLICT, "No se pudo guardar por una restricción de la base de datos.");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> cuerpoInvalido(HttpMessageNotReadableException error) {
        return respuesta(HttpStatus.BAD_REQUEST, "Los datos enviados no tienen el formato correcto.");
    }

    @SuppressWarnings("deprecation")
	@ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<Map<String, String>> archivoGrande(MaxUploadSizeExceededException error) {
        return respuesta(HttpStatus.PAYLOAD_TOO_LARGE, "El archivo supera el tamaño permitido.");
    }

    /** Junta los mensajes de toda la cadena de causas (el texto de PostgreSQL va en la más profunda). */
    private static String detalle(Throwable error) {
        StringBuilder sb = new StringBuilder();
        for (Throwable t = error; t != null; t = t.getCause()) {
            if (t.getMessage() != null) {
                sb.append(t.getMessage()).append(' ');
            }
            if (t.getCause() == t) {
                break;
            }
        }
        return sb.toString();
    }

    private static ResponseEntity<Map<String, String>> respuesta(HttpStatus estado, String mensaje) {
        return ResponseEntity.status(estado).body(Map.of("mensaje", mensaje));
    }
}
