package com.deepsource.usuarios.controller;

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
import org.springframework.web.bind.annotation.RestController;

import com.deepsource.usuarios.model.LoginRequest;
import com.deepsource.usuarios.model.PerfilRequest;
import com.deepsource.usuarios.model.RecuperarRequest;
import com.deepsource.usuarios.model.RecuperarRespuesta;
import com.deepsource.usuarios.model.RegistroRequest;
import com.deepsource.usuarios.model.RestablecerRequest;
import com.deepsource.usuarios.model.RolRequest;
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

    //Este es el bloque del registro de una cuenta nueva: 201 o 409 si el correo ya existe
    @PostMapping
    public ResponseEntity<Usuario> registrar(@Valid @RequestBody RegistroRequest datos) {
        Usuario nuevo = usuarioService.registrar(datos.getNombre(), datos.getCorreo(), datos.getClave(), datos.getCargo());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    //Este es el bloque que pide el código para recuperar la contraseña
    @PostMapping("/recuperar")
    public ResponseEntity<RecuperarRespuesta> recuperar(@Valid @RequestBody RecuperarRequest datos) {
        String codigo = usuarioService.generarCodigo(datos.getCorreo());
        return ResponseEntity.ok(new RecuperarRespuesta("Código enviado, vence en 15 minutos", codigo));
    }

    //Este es el bloque que pone la contraseña nueva con el código
    @PostMapping("/restablecer")
    public ResponseEntity<Void> restablecer(@Valid @RequestBody RestablecerRequest datos) {
        usuarioService.restablecerClave(datos.getCorreo(), datos.getCodigo(), datos.getClaveNueva());
        return ResponseEntity.noContent().build();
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

    //Este es el bloque que modifica el perfil (nombre y cargo)
    @PutMapping("/{id}")
    public ResponseEntity<Usuario> actualizar(@PathVariable Integer id, @Valid @RequestBody PerfilRequest datos) {
        return ResponseEntity.ok(usuarioService.actualizarPerfil(id, datos.getNombre(), datos.getCargo()));
    }

    //Este es el bloque con que el administrador cambia el rol
    @PutMapping("/{id}/rol")
    public ResponseEntity<Usuario> cambiarRol(@PathVariable Integer id, @Valid @RequestBody RolRequest datos) {
        return ResponseEntity.ok(usuarioService.cambiarRol(id, datos.getPerfil()));
    }

    //Este es el bloque que borra una cuenta: 204 o 404
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        usuarioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    //Este es el bloque que entrega el equipo de un líder
    @GetMapping("/{id}/equipo")
    public ResponseEntity<List<Usuario>> equipo(@PathVariable Integer id) {
        return ResponseEntity.ok(usuarioService.equipoDe(id));
    }
}
