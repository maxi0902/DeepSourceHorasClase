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

import com.deepsource.proyectos.model.Registro;
import com.deepsource.proyectos.service.RegistroService;

import jakarta.validation.Valid;

//Este es el bloque de los endpoints de registros de horas
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/registros")
public class RegistroController {

    @Autowired
    private RegistroService registroService;

    //Este es el bloque que busca registros por persona y fechas (los tres filtros son opcionales)
    @GetMapping
    public ResponseEntity<List<Registro>> listar(@RequestParam(required = false) Integer usuarioId,
                                                 @RequestParam(required = false) String desde,
                                                 @RequestParam(required = false) String hasta) {
        return ResponseEntity.ok(registroService.buscar(usuarioId, desde, hasta));
    }

    //Este es el bloque que crea un registro (201)
    @PostMapping
    public ResponseEntity<Registro> crear(@Valid @RequestBody Registro registro) {
        return ResponseEntity.status(HttpStatus.CREATED).body(registroService.save(registro));
    }

    //Este es el bloque que corrige un registro o responde 404
    @PutMapping("/{id}")
    public ResponseEntity<Registro> corregir(@PathVariable Integer id, @Valid @RequestBody Registro registro) {
        Registro corregido = registroService.update(id, registro);
        if (corregido == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(corregido);
    }

    //Este es el bloque que borra un registro: 204 o 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> borrar(@PathVariable Integer id) {
        if (registroService.delete(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
