package com.deepsource.usuarios.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//Este es el bloque de la tabla de usuarios
@Entity
@Table(name = "usuarios")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Usuario {

    //Este es el bloque de los 4 roles que existen
    public static final String DEV = "DEV";
    public static final String LEADER = "LEADER";
    public static final String PRACTICANTE = "PRACTICANTE";
    public static final String ADMIN = "ADMIN";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String correo;

    //Este es el bloque de la clave cifrada, que nunca se envía en las respuestas
    @JsonIgnore
    @Column(nullable = false)
    private String clave;

    private String perfil;

    private String cargo;

    @Column(name = "lider_id")
    private Integer liderId;

    //Este es el bloque del código para recuperar la contraseña (tampoco se envía)
    @JsonIgnore
    @Column(name = "codigo_recuperacion")
    private String codigoRecuperacion;

    @JsonIgnore
    @Column(name = "codigo_vence")
    private Long codigoVence;

    //Este es el bloque del constructor sin el código de recuperación (lo usan los datos de prueba)
    public Usuario(Integer id, String nombre, String correo, String clave, String perfil, String cargo, Integer liderId) {
        this(id, nombre, correo, clave, perfil, cargo, liderId, null, null);
    }
}
