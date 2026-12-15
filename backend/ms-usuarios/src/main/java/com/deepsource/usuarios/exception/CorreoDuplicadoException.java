package com.deepsource.usuarios.exception;

import org.springframework.http.HttpStatus;

//Este es el bloque del error 409: ya hay una cuenta con ese correo
public class CorreoDuplicadoException extends UsuarioException {

    public CorreoDuplicadoException() {
        super("Ese correo ya tiene una cuenta");
    }

    @Override
    public HttpStatus getEstado() {
        return HttpStatus.CONFLICT;
    }
}
