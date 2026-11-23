package com.deepsource.usuarios.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.deepsource.usuarios.model.LoginRequest;
import com.deepsource.usuarios.model.Usuario;
import com.deepsource.usuarios.service.UsuarioService;

import jakarta.validation.Valid;

//Este es el bloque de los endpoints de usuarios
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/v1/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioService usuarioService;

    //Este es el bloque del login: 200 con el usuario o 401 si no coincide
    @PostMapping("/login")
    public ResponseEntity<Usuario> login(@Valid @RequestBody LoginRequest datos) {
        Usuario usuario = usuarioService.login(datos.getCorreo(), datos.getClave());
        if (usuario == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        return ResponseEntity.ok(usuario);
    }

    //Este es el bloque que lista todos los usuarios
    @GetMapping
    public ResponseEntity<List<Usuario>> listar() {
        return ResponseEntity.ok(usuarioService.findAll());
    }

    //Este es el bloque que entrega un usuario o 404 si no existe
    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtener(@PathVariable Integer id) {
        Usuario usuario = usuarioService.findById(id);
        if (usuario == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(usuario);
    }

    //Este es el bloque que entrega el equipo de un líder
    @GetMapping("/{id}/equipo")
    public ResponseEntity<List<Usuario>> equipo(@PathVariable Integer id) {
        return ResponseEntity.ok(usuarioService.equipoDe(id));
    }
}
