package com.deepsource.proyectos.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.deepsource.proyectos.model.ProyectoUsuario;

//Este es el bloque del repositorio de quién está en cada proyecto
@Repository
public interface ProyectoUsuarioRepository extends JpaRepository<ProyectoUsuario, Integer> {

    List<ProyectoUsuario> findByProyectoId(Integer proyectoId);

    List<ProyectoUsuario> findByUsuarioId(Integer usuarioId);

    List<ProyectoUsuario> findByProyectoIdAndUsuarioId(Integer proyectoId, Integer usuarioId);
}
