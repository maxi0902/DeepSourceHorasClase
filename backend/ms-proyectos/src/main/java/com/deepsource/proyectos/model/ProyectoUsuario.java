package com.deepsource.proyectos.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Este es el bloque de la tabla que dice quién está en cada proyecto
@Entity
@Table(name = "proyecto_usuario")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProyectoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "proyecto_id")
    private Integer proyectoId;

    @Column(name = "usuario_id")
    private Integer usuarioId;
}
