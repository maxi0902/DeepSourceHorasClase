package com.deepsource.usuarios.exception;

import org.springframework.http.HttpStatus;

//Este es el bloque de la excepción base: cada hija dice con qué código HTTP se responde
public abstract class UsuarioException extends RuntimeException {

    protected UsuarioException(String mensaje) {
        super(mensaje);
    }

    public abstract HttpStatus getEstado();
}
