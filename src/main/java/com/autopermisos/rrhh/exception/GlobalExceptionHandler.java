package com.autopermisos.rrhh.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(
            MethodArgumentNotValidException excepcion,
            HttpServletRequest peticion) {

        Map<String, String> detalles = new LinkedHashMap<>();
        excepcion.getBindingResult().getFieldErrors().forEach(error ->
                detalles.putIfAbsent(error.getField(), error.getDefaultMessage()));

        return construir(
                HttpStatus.BAD_REQUEST,
                "La solicitud contiene datos inválidos",
                peticion,
                detalles);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJsonInvalido(
            HttpMessageNotReadableException excepcion,
            HttpServletRequest peticion) {

        return construir(
                HttpStatus.BAD_REQUEST,
                "El cuerpo de la solicitud no es válido",
                peticion,
                Map.of());
    }

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public ResponseEntity<ErrorResponse> manejarNoEncontrado(
            RecursoNoEncontradoException excepcion,
            HttpServletRequest peticion) {

        return construir(HttpStatus.NOT_FOUND, excepcion.getMessage(), peticion, Map.of());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<ErrorResponse> manejarReglaNegocio(
            ReglaNegocioException excepcion,
            HttpServletRequest peticion) {

        return construir(HttpStatus.CONFLICT, excepcion.getMessage(), peticion, Map.of());
    }

    @ExceptionHandler(ValidacionNegocioException.class)
    public ResponseEntity<ErrorResponse> manejarValidacionNegocio(
            ValidacionNegocioException excepcion,
            HttpServletRequest peticion) {

        return construir(HttpStatus.UNPROCESSABLE_ENTITY, excepcion.getMessage(), peticion, Map.of());
    }

    private ResponseEntity<ErrorResponse> construir(
            HttpStatus estado,
            String mensaje,
            HttpServletRequest peticion,
            Map<String, String> detalles) {

        ErrorResponse error = new ErrorResponse(
                Instant.now(),
                estado.value(),
                estado.getReasonPhrase(),
                mensaje,
                peticion.getRequestURI(),
                detalles);

        return ResponseEntity.status(estado).body(error);
    }
}
