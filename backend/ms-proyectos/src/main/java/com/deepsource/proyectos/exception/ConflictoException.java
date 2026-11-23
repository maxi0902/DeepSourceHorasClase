package com.deepsource.proyectos.exception;

//Este es el bloque del error 409: la acción choca con datos que ya existen
public class ConflictoException extends RuntimeException {

    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
