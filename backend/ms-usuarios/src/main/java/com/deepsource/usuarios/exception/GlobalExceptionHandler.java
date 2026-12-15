package com.deepsource.usuarios.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

//Este es el bloque que convierte los errores en respuestas HTTP
@RestControllerAdvice
public class GlobalExceptionHandler {

    //Este es el bloque que responde 400 cuando un dato no es válido
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> manejarValidaciones(MethodArgumentNotValidException ex) {
        Map<String, String> errores = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error ->
            errores.put(error.getField(), error.getDefaultMessage())
        );
        return new ResponseEntity<>(errores, HttpStatus.BAD_REQUEST);
    }

    //Este es el bloque de nuestras excepciones: cada una sabe su código (polimorfismo)
    @ExceptionHandler(UsuarioException.class)
    public ResponseEntity<Map<String, String>> manejarUsuario(UsuarioException ex) {
        return new ResponseEntity<>(Map.of("error", ex.getMessage()), ex.getEstado());
    }
}
