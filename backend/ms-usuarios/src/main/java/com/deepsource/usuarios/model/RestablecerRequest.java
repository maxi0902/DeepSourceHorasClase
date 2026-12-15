package com.deepsource.usuarios.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Este es el bloque de los datos para poner una clave nueva con el código
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RestablecerRequest {

    @NotBlank(message = "El correo es obligatorio")
    private String correo;

    @Pattern(regexp = "\\d{6}", message = "El código tiene 6 números")
    private String codigo;

    @NotBlank(message = "La clave es obligatoria")
    @Size(min = 6, message = "La clave debe tener al menos 6 caracteres")
    private String claveNueva;
}
