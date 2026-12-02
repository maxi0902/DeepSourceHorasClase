package com.deepsource.proyectos.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deepsource.proyectos.exception.ConflictoException;
import com.deepsource.proyectos.model.Tarea;
import com.deepsource.proyectos.repository.RegistroRepository;
import com.deepsource.proyectos.repository.TareaRepository;

//Este es el bloque del servicio de tareas
@Service
public class TareaService {

    private static final Logger log = LoggerFactory.getLogger(TareaService.class);

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private RegistroRepository registroRepository;

    //Este es el bloque que entrega las tareas de un proyecto, o todas si no viene el proyecto
    public List<Tarea> porProyecto(Integer proyectoId) {
        if (proyectoId == null) {
            return tareaRepository.findAll();
        }
        return tareaRepository.findByProyectoId(proyectoId);
    }

    //Este es el bloque que guarda una tarea nueva; si no trae estado, parte como Abierta (TODO)
    public Tarea save(Tarea tarea) {
        if (tarea.getEstado() == null || tarea.getEstado().isBlank()) {
            tarea.setEstado("TODO");
        }
        if (tarea.getUrgente() == null) {
            tarea.setUrgente(false);
        }
        log.info("Guardando tarea: {}", tarea.getNombre());
        return tareaRepository.save(tarea);
    }

    //Este es el bloque que cambia el estado de una tarea
    public Tarea cambiarEstado(Integer id, String estado) {
        Tarea tarea = tareaRepository.findById(id).orElse(null);
        if (tarea == null) {
            return null;
        }
        tarea.setEstado(estado);
        return tareaRepository.save(tarea);
    }

    //Este es el bloque que deja a un trabajador tomar una tarea disponible
    public Tarea tomar(Integer id, Integer usuarioId) {
        Tarea tarea = tareaRepository.findById(id).orElse(null);
        if (tarea == null) {
            return null;
        }
        if (tarea.getUsuarioId() != null) {
            throw new ConflictoException("Otra persona ya tomó esta tarea");
        }
        tarea.setUsuarioId(usuarioId);
        if ("BACKLOG".equals(tarea.getEstado())) {
            tarea.setEstado("TODO");
        }
        log.info("El usuario {} tomó la tarea {}", usuarioId, id);
        return tareaRepository.save(tarea);
    }

    //Este es el bloque que borra una tarea si no tiene horas registradas
    public boolean delete(Integer id) {
        if (!tareaRepository.existsById(id)) {
            return false;
        }
        if (registroRepository.existsByTareaId(id)) {
            throw new ConflictoException("Tiene horas registradas");
        }
        tareaRepository.deleteById(id);
        return true;
    }
}
