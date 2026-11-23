package com.deepsource.proyectos.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deepsource.proyectos.exception.ConflictoException;
import com.deepsource.proyectos.model.Proyecto;
import com.deepsource.proyectos.model.ProyectoUsuario;
import com.deepsource.proyectos.model.Tarea;
import com.deepsource.proyectos.repository.ProyectoRepository;
import com.deepsource.proyectos.repository.ProyectoUsuarioRepository;
import com.deepsource.proyectos.repository.RegistroRepository;
import com.deepsource.proyectos.repository.TareaRepository;

//Este es el bloque del servicio de proyectos y sus integrantes
@Service
public class ProyectoService {

    private static final Logger log = LoggerFactory.getLogger(ProyectoService.class);

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private ProyectoUsuarioRepository proyectoUsuarioRepository;

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private RegistroRepository registroRepository;

    //Este es el bloque que lista todos los proyectos
    public List<Proyecto> findAll() {
        return proyectoRepository.findAll();
    }

    //Este es el bloque que entrega solo los proyectos donde está una persona
    public List<Proyecto> findByUsuario(Integer usuarioId) {
        List<Proyecto> proyectos = new ArrayList<>();
        for (ProyectoUsuario fila : proyectoUsuarioRepository.findByUsuarioId(usuarioId)) {
            proyectoRepository.findById(fila.getProyectoId()).ifPresent(proyectos::add);
        }
        return proyectos;
    }

    //Este es el bloque que busca un proyecto por su id
    public Proyecto findById(Integer id) {
        return proyectoRepository.findById(id).orElse(null);
    }

    //Este es el bloque que guarda un proyecto nuevo
    public Proyecto save(Proyecto proyecto) {
        if (proyecto.getUrgente() == null) {
            proyecto.setUrgente(false);
        }
        if (proyecto.getAvance() == null) {
            proyecto.setAvance(0);
        }
        log.info("Guardando proyecto: {}", proyecto.getNombre());
        return proyectoRepository.save(proyecto);
    }

    //Este es el bloque que actualiza un proyecto, o devuelve null si no existe
    public Proyecto update(Integer id, Proyecto proyecto) {
        if (!proyectoRepository.existsById(id)) {
            return null;
        }
        proyecto.setId(id);
        if (proyecto.getUrgente() == null) {
            proyecto.setUrgente(false);
        }
        return proyectoRepository.save(proyecto);
    }

    //Este es el bloque que borra un proyecto con sus integrantes y tareas, si no tiene horas
    public boolean delete(Integer id) {
        if (registroRepository.existsByProyectoId(id)) {
            throw new ConflictoException("Tiene horas registradas");
        }
        if (!proyectoRepository.existsById(id)) {
            return false;
        }
        proyectoUsuarioRepository.deleteAll(proyectoUsuarioRepository.findByProyectoId(id));
        tareaRepository.deleteAll(tareaRepository.findByProyectoId(id));
        proyectoRepository.deleteById(id);
        log.info("Proyecto {} eliminado", id);
        return true;
    }

    //Este es el bloque que entrega los ids de las personas de un proyecto
    public List<Integer> integrantes(Integer id) {
        List<Integer> ids = new ArrayList<>();
        for (ProyectoUsuario fila : proyectoUsuarioRepository.findByProyectoId(id)) {
            ids.add(fila.getUsuarioId());
        }
        return ids;
    }

    //Este es el bloque que agrega una persona a un proyecto, sin repetirla
    public void asignar(Integer id, Integer usuarioId) {
        if (proyectoUsuarioRepository.findByProyectoIdAndUsuarioId(id, usuarioId).isEmpty()) {
            proyectoUsuarioRepository.save(new ProyectoUsuario(null, id, usuarioId));
        }
    }

    //Este es el bloque que quita a una persona de un proyecto y deja libres sus tareas
    public void quitar(Integer id, Integer usuarioId) {
        proyectoUsuarioRepository.deleteAll(proyectoUsuarioRepository.findByProyectoIdAndUsuarioId(id, usuarioId));
        for (Tarea tarea : tareaRepository.findByProyectoIdAndUsuarioId(id, usuarioId)) {
            tarea.setUsuarioId(null);
            tareaRepository.save(tarea);
        }
    }
}
