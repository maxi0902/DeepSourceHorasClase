package com.deepsource.usuarios.model;

import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Este es el bloque del rol nuevo que el administrador le pone a una persona
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RolRequest {

    @Pattern(regexp = "DEV|LEADER|PRACTICANTE|ADMIN", message = "El rol debe ser DEV, LEADER, PRACTICANTE o ADMIN")
    private String perfil;
}
