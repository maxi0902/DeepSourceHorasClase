package com.deepsource.proyectos.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.deepsource.proyectos.model.Tarea;
import com.deepsource.proyectos.service.TareaService;

import jakarta.validation.Valid;

//Este es el bloque de los endpoints de tareas
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/tareas")
public class TareaController {

    @Autowired
    private TareaService tareaService;

    //Este es el bloque que lista las tareas de un proyecto, o todas
    @GetMapping
    public ResponseEntity<List<Tarea>> listar(@RequestParam(required = false) Integer proyectoId) {
        return ResponseEntity.ok(tareaService.porProyecto(proyectoId));
    }

    //Este es el bloque que crea una tarea (201)
    @PostMapping
    public ResponseEntity<Tarea> crear(@Valid @RequestBody Tarea tarea) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tareaService.save(tarea));
    }

    //Este es el bloque que cambia el estado de una tarea
    @PutMapping("/{id}")
    public ResponseEntity<Tarea> cambiarEstado(@PathVariable Integer id, @RequestBody Tarea datos) {
        Tarea tarea = tareaService.cambiarEstado(id, datos.getEstado());
        if (tarea == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(tarea);
    }

    //Este es el bloque que deja a un trabajador tomar la tarea: 200, 404 o 409
    @PutMapping("/{id}/tomar/{usuarioId}")
    public ResponseEntity<Tarea> tomar(@PathVariable Integer id, @PathVariable Integer usuarioId) {
        Tarea tarea = tareaService.tomar(id, usuarioId);
        if (tarea == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(tarea);
    }

    //Este es el bloque que borra una tarea: 204, 404 o 409 si tiene horas
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Integer id) {
        if (tareaService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
