package com.deepsource.proyectos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deepsource.proyectos.model.Registro;

//Este es el bloque del repositorio de registros de horas
@Repository
public interface RegistroRepository extends JpaRepository<Registro, Integer> {

    boolean existsByProyectoId(Integer proyectoId);

    boolean existsByTareaId(Integer tareaId);

    List<Registro> findByUsuarioId(Integer usuarioId);
}
