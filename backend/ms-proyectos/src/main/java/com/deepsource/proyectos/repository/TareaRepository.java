package com.deepsource.proyectos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deepsource.proyectos.model.Tarea;

//Este es el bloque del repositorio de tareas
@Repository
public interface TareaRepository extends JpaRepository<Tarea, Integer> {

    List<Tarea> findByProyectoId(Integer proyectoId);

    List<Tarea> findByProyectoIdAndUsuarioId(Integer proyectoId, Integer usuarioId);
}
