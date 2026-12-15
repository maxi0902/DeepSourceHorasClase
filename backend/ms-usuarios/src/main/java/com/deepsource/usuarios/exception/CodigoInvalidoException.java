package com.deepsource.usuarios.exception;

import org.springframework.http.HttpStatus;

//Este es el bloque del error 400: el código de recuperación no coincide o ya venció
public class CodigoInvalidoException extends UsuarioException {

    public CodigoInvalidoException() {
        super("El código no es correcto o ya venció");
    }

    @Override
    public HttpStatus getEstado() {
        return HttpStatus.BAD_REQUEST;
    }
}
