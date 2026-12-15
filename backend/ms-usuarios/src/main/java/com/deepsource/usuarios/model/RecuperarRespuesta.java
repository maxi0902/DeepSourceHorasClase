package com.deepsource.usuarios.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Este es el bloque de la respuesta al pedir el código: como no hay servidor de correo, el código se devuelve aquí
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecuperarRespuesta {
    private String mensaje;
    private String codigo;
}
