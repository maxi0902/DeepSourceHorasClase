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

import com.deepsource.proyectos.model.Proyecto;
import com.deepsource.proyectos.service.ProyectoService;

import jakarta.validation.Valid;

//Este es el bloque de los endpoints de proyectos e integrantes
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/proyectos")
public class ProyectoController {

    @Autowired
    private ProyectoService proyectoService;

    //Este es el bloque que lista los proyectos; con usuarioId, solo los de esa persona
    @GetMapping
    public ResponseEntity<List<Proyecto>> listar(@RequestParam(required = false) Integer usuarioId) {
        if (usuarioId != null) {
            return ResponseEntity.ok(proyectoService.findByUsuario(usuarioId));
        }
        return ResponseEntity.ok(proyectoService.findAll());
    }

    //Este es el bloque que entrega un proyecto o 404
    @GetMapping("/{id}")
    public ResponseEntity<Proyecto> obtener(@PathVariable Integer id) {
        Proyecto proyecto = proyectoService.findById(id);
        if (proyecto == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(proyecto);
    }

    //Este es el bloque que crea un proyecto (201)
    @PostMapping
    public ResponseEntity<Proyecto> crear(@Valid @RequestBody Proyecto proyecto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(proyectoService.save(proyecto));
    }

    //Este es el bloque que actualiza un proyecto o responde 404
    @PutMapping("/{id}")
    public ResponseEntity<Proyecto> actualizar(@PathVariable Integer id, @Valid @RequestBody Proyecto proyecto) {
        Proyecto actualizado = proyectoService.update(id, proyecto);
        if (actualizado == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(actualizado);
    }

    //Este es el bloque que borra un proyecto: 204, 404 o 409 si tiene horas
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Integer id) {
        if (proyectoService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    //Este es el bloque que entrega los ids de las personas del proyecto
    @GetMapping("/{id}/integrantes")
    public ResponseEntity<List<Integer>> integrantes(@PathVariable Integer id) {
        return ResponseEntity.ok(proyectoService.integrantes(id));
    }

    //Este es el bloque que agrega una persona al proyecto
    @PostMapping("/{id}/integrantes/{usuarioId}")
    public ResponseEntity<Void> asignar(@PathVariable Integer id, @PathVariable Integer usuarioId) {
        proyectoService.asignar(id, usuarioId);
        return ResponseEntity.ok().build();
    }

    //Este es el bloque que quita una persona del proyecto
    @DeleteMapping("/{id}/integrantes/{usuarioId}")
    public ResponseEntity<Void> quitar(@PathVariable Integer id, @PathVariable Integer usuarioId) {
        proyectoService.quitar(id, usuarioId);
        return ResponseEntity.noContent().build();
    }
}
