package com.deepsource.proyectos.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deepsource.proyectos.model.Proyecto;

//Este es el bloque del repositorio de proyectos
@Repository
public interface ProyectoRepository extends JpaRepository<Proyecto, Integer> {
}
