package com.autopermisos.rrhh.exception;

import java.net.URI;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> manejarValidacion(
            MethodArgumentNotValidException excepcion,
            HttpServletRequest peticion) {

        Map<String, String> detalles = new LinkedHashMap<>();
        excepcion.getBindingResult().getFieldErrors().forEach(error ->
                detalles.putIfAbsent(error.getField(), error.getDefaultMessage()));

        return construir(HttpStatus.BAD_REQUEST, "La solicitud contiene datos inválidos", peticion, detalles);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> manejarJsonInvalido(
            HttpMessageNotReadableException excepcion,
            HttpServletRequest peticion) {

        return construir(HttpStatus.BAD_REQUEST, "El cuerpo de la solicitud no es válido", peticion, Map.of());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ProblemDetail> manejarParametroInvalido(
            MethodArgumentTypeMismatchException excepcion,
            HttpServletRequest peticion) {

        return construir(HttpStatus.BAD_REQUEST,
                "El parámetro '" + excepcion.getName() + "' no tiene un valor válido", peticion, Map.of());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ProblemDetail> manejarNoEncontrado(
            RecursoNoEncontradoException excepcion,
            HttpServletRequest peticion) {

        return construir(HttpStatus.NOT_FOUND, excepcion.getMessage(), peticion, Map.of());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ProblemDetail> manejarReglaNegocio(
            ReglaNegocioException excepcion,
            HttpServletRequest peticion) {

        return construir(HttpStatus.CONFLICT, excepcion.getMessage(), peticion, Map.of());
    }

    private ResponseEntity<ProblemDetail> construir(
            HttpStatus estado,
            String mensaje,
            HttpServletRequest peticion,
            Map<String, String> detalles) {

        ProblemDetail error = ProblemDetail.forStatusAndDetail(estado, mensaje);
        error.setInstance(URI.create(peticion.getRequestURI()));
        error.setProperty("timestamp", Instant.now());
        if (!detalles.isEmpty()) {
            error.setProperty("detalles", detalles);
        }
        return ResponseEntity.status(estado).body(error);
    }
}
