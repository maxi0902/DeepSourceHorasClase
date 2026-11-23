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

//Este es el bloque de la tabla de registros de horas
@Entity
@Table(name = "registros")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Registro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "El usuario es obligatorio")
    @Column(name = "usuario_id")
    private Integer usuarioId;

    @NotNull(message = "El proyecto es obligatorio")
    @Column(name = "proyecto_id")
    private Integer proyectoId;

    @NotNull(message = "La tarea es obligatoria")
    @Column(name = "tarea_id")
    private Integer tareaId;

    @NotBlank(message = "La fecha es obligatoria")
    private String fecha;

    @NotNull(message = "Los minutos son obligatorios")
    @Min(value = 1, message = "Registra al menos 1 minuto")
    @Max(value = 1440, message = "No puedes registrar más de 24 horas")
    private Integer minutos;

    @NotBlank(message = "El tipo de hora es obligatorio")
    @Column(name = "tipo_hora")
    private String tipoHora;

    private String descripcion;
}
