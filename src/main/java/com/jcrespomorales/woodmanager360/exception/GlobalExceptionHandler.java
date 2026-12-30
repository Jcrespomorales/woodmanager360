package com.jcrespomorales.woodmanager360.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.HashMap;

@RestControllerAdvice
/**
 * Manejador global de excepciones para la API.
 *
 * Centraliza la conversion de excepciones de negocio y validacion
 * en respuestas HTTP claras y consistentes para el cliente.
 */
public class GlobalExceptionHandler {

    // Esta clase recoge errores de la app y los convierte en respuestas claras para el cliente.

    /**
     * Gestiona la excepcion cuando un recurso solicitado no existe.
     *
     * @param ex excepcion lanzada al no encontrar el recurso
     * @return respuesta con estado 404 y mensaje de error
     */
    @ExceptionHandler(
            RecursoNoEncontradoException.class)
    public ResponseEntity<Map<String, String>>
            manejarRecursoNoEncontrado(
                    RecursoNoEncontradoException ex) {

        // Si se pide un dato que no existe, devuelve un "no encontrado" (404) con un mensaje.
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(
                        Map.of(
                                "error",
                                ex.getMessage()));
    }
    
    /**
     * Gestiona errores de validacion en datos de entrada.
     *
     * @param ex excepcion con el detalle de errores por campo
     * @return respuesta con estado 400 y mapa campo-mensaje
     */
    @ExceptionHandler(
            MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>>
            manejarValidaciones(
                    MethodArgumentNotValidException ex) {

        // Si faltan datos o son incorrectos, devuelve que la peticion es invalida (400).
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errores.put(
                                error.getField(),
                                error.getDefaultMessage()));

        return ResponseEntity.badRequest()
                .body(errores);
    }
    
    /**
     * Gestiona errores en los argumentos recibidos.
     *
     * @param ex excepción producida
     * @return respuesta HTTP 400
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> manejarArgumentoInvalido(
            IllegalArgumentException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", ex.getMessage()));
    }
    
    /**
     * Gestiona conflictos con las reglas de negocio.
     *
     * @param ex excepción producida
     * @return respuesta HTTP 409
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> manejarEstadoInvalido(
            IllegalStateException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }
}