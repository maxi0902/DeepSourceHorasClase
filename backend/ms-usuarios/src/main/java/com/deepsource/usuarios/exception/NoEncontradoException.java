package com.deepsource.usuarios.exception;

import org.springframework.http.HttpStatus;

//Este es el bloque del error 404: la persona no existe
public class NoEncontradoException extends UsuarioException {

    public NoEncontradoException(String mensaje) {
        super(mensaje);
    }

    @Override
    public HttpStatus getEstado() {
        return HttpStatus.NOT_FOUND;
    }
}
