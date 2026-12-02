package com.deepsource.usuarios.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.deepsource.usuarios.model.Usuario;
import com.deepsource.usuarios.repository.UsuarioRepository;

//Este es el bloque del servicio de usuarios
@Service
public class UsuarioService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

    @Autowired
    private UsuarioRepository repository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    //Este es el bloque del login: busca el correo y compara la clave cifrada
    public Usuario login(String correo, String clave) {
        Usuario usuario = repository.findByCorreo(correo).orElse(null);
        if (usuario == null || !encoder.matches(clave, usuario.getClave())) {
            log.warn("Login fallido para {}", correo);
            return null;
        }
        log.info("Login correcto de {}", correo);
        return usuario;
    }

    //Este es el bloque que lista todos los usuarios
    public List<Usuario> findAll() {
        return repository.findAll();
    }

    //Este es el bloque que busca un usuario por su id
    public Usuario findById(Integer id) {
        return repository.findById(id).orElse(null);
    }

    //Este es el bloque que entrega el equipo de un líder
    public List<Usuario> equipoDe(Integer liderId) {
        return repository.findByLiderId(liderId);
    }

    //Este es el bloque que cifra una clave antes de guardarla
    public String cifrar(String clave) {
        return encoder.encode(clave);
    }
}
