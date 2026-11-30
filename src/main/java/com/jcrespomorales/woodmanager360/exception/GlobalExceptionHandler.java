package com.jcrespomorales.woodmanager360.exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.MethodArgumentNotValidException;
import java.util.HashMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Esta clase recoge errores de la app y los convierte en respuestas claras para el cliente.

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
}