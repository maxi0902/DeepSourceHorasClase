package com.deepsource.proyectos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Este es el bloque de la tabla de tareas; si usuarioId es null, la tarea está disponible
@Entity
@Table(name = "tareas")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Tarea {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "El proyecto es obligatorio")
    @Column(name = "proyecto_id")
    private Integer proyectoId;

    @NotBlank(message = "El nombre es obligatorio")
    private String nombre;

    private String estado;

    private Boolean urgente;

    @Column(name = "usuario_id")
    private Integer usuarioId;
}
