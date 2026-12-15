package com.deepsource.usuarios.service;

import java.security.SecureRandom;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.deepsource.usuarios.exception.CodigoInvalidoException;
import com.deepsource.usuarios.exception.CorreoDuplicadoException;
import com.deepsource.usuarios.exception.NoEncontradoException;
import com.deepsource.usuarios.model.Usuario;
import com.deepsource.usuarios.repository.UsuarioRepository;

//Este es el bloque del servicio de usuarios
@Service
public class UsuarioService {

    private static final Logger log = LoggerFactory.getLogger(UsuarioService.class);

    //Este es el bloque de cuánto dura el código de recuperación: 15 minutos
    static final long DURACION_CODIGO = 15 * 60 * 1000L;

    @Autowired
    private UsuarioRepository repository;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final SecureRandom random = new SecureRandom();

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

    //Este es el bloque del registro: toda cuenta nueva parte como practicante y el admin le cambia el rol
    public Usuario registrar(String nombre, String correo, String clave, String cargo) {
        String correoLimpio = correo.trim().toLowerCase();
        if (repository.findByCorreo(correoLimpio).isPresent()) {
            throw new CorreoDuplicadoException();
        }
        Usuario nuevo = new Usuario(null, nombre.trim(), correoLimpio, cifrar(clave), Usuario.PRACTICANTE, cargo.trim(), null);
        log.info("Cuenta nueva para {}", correoLimpio);
        return repository.save(nuevo);
    }

    //Este es el bloque que cambia el nombre y el cargo
    public Usuario actualizarPerfil(Integer id, String nombre, String cargo) {
        Usuario usuario = buscarOFallar(id);
        usuario.setNombre(nombre.trim());
        usuario.setCargo(cargo.trim());
        return repository.save(usuario);
    }

    //Este es el bloque que crea un código de 6 números que vence en 15 minutos
    public String generarCodigo(String correo) {
        Usuario usuario = repository.findByCorreo(correo.trim().toLowerCase())
            .orElseThrow(() -> new NoEncontradoException("No hay una cuenta con ese correo"));
        String codigo = String.format("%06d", random.nextInt(1_000_000));
        usuario.setCodigoRecuperacion(codigo);
        usuario.setCodigoVence(System.currentTimeMillis() + DURACION_CODIGO);
        repository.save(usuario);
        log.info("Código de recuperación creado para {}", usuario.getCorreo());
        return codigo;
    }

    //Este es el bloque que pone la clave nueva si el código coincide y no ha vencido
    public void restablecerClave(String correo, String codigo, String claveNueva) {
        Usuario usuario = repository.findByCorreo(correo.trim().toLowerCase())
            .orElseThrow(() -> new NoEncontradoException("No hay una cuenta con ese correo"));
        boolean vencido = usuario.getCodigoVence() == null || usuario.getCodigoVence() < System.currentTimeMillis();
        if (usuario.getCodigoRecuperacion() == null || !usuario.getCodigoRecuperacion().equals(codigo) || vencido) {
            throw new CodigoInvalidoException();
        }
        usuario.setClave(cifrar(claveNueva));
        usuario.setCodigoRecuperacion(null);
        usuario.setCodigoVence(null);
        repository.save(usuario);
    }

    //Este es el bloque que usa el administrador para cambiar el rol de una persona
    public Usuario cambiarRol(Integer id, String perfil) {
        Usuario usuario = buscarOFallar(id);
        usuario.setPerfil(perfil);
        return repository.save(usuario);
    }

    //Este es el bloque que borra una cuenta
    public void eliminar(Integer id) {
        repository.delete(buscarOFallar(id));
    }

    private Usuario buscarOFallar(Integer id) {
        return repository.findById(id).orElseThrow(() -> new NoEncontradoException("No existe el usuario " + id));
    }
}
