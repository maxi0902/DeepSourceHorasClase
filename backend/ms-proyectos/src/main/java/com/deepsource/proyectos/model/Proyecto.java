package com.deepsource.proyectos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Este es el bloque de la tabla de proyectos
@Entity
@Table(name = "proyectos")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Proyecto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    @NotBlank(message = "El cliente es obligatorio")
    private String cliente;

    @NotNull(message = "El líder es obligatorio")
    @Column(name = "lider_id")
    private Integer liderId;

    @Min(value = 0, message = "El avance va de 0 a 100")
    @Max(value = 100, message = "El avance va de 0 a 100")
    private Integer avance;

    @NotBlank(message = "El estado es obligatorio")
    private String estado;

    @Column(name = "fecha_fin")
    private String fechaFin;

    private Boolean urgente;

    private String color;
}
