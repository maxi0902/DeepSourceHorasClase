package com.deepsource.usuarios.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Este es el bloque del correo para pedir el código de recuperación
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RecuperarRequest {

    @NotBlank(message = "El correo es obligatorio")
    private String correo;
}
