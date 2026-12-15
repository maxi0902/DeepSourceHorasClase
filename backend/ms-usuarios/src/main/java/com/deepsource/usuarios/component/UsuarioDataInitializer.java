package com.deepsource.usuarios.component;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.deepsource.usuarios.model.Usuario;
import com.deepsource.usuarios.repository.UsuarioRepository;
import com.deepsource.usuarios.service.UsuarioService;

//Este es el bloque que carga los usuarios de prueba la primera vez
@Component
public class UsuarioDataInitializer implements CommandLineRunner {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private UsuarioService usuarioService;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() == 0) {
            String clave = usuarioService.cifrar("horas123");

            usuarioRepository.save(new Usuario(null, "Luis Gómez", "luis.gomez@deepsource.cl", clave, "DEV", "Desarrollador", 2));
            usuarioRepository.save(new Usuario(null, "Ana Pérez", "ana.perez@deepsource.cl", clave, "LEADER", "Líder de proyecto", null));
            usuarioRepository.save(new Usuario(null, "Camila Torres", "camila.torres@deepsource.cl", clave, "DEV", "Desarrolladora", 2));
            usuarioRepository.save(new Usuario(null, "Diego Fuentes", "diego.fuentes@deepsource.cl", clave, "DEV", "QA", 2));
            usuarioRepository.save(new Usuario(null, "Javiera Muñoz", "javiera.munoz@deepsource.cl", clave, "DEV", "Desarrolladora", 2));
            usuarioRepository.save(new Usuario(null, "Matías Herrera", "matias.herrera@deepsource.cl", clave, "DEV", "Desarrollador", 2));

            System.out.println("Datos de prueba: 6 usuarios creados con la clave horas123");
        }

        //Este es el bloque de los roles que se agregaron después: se crean aunque la base ya exista
        crearSiNoExiste("Sofía Rojas", "sofia.rojas@deepsource.cl", Usuario.PRACTICANTE, "Practicante", 2);
        crearSiNoExiste("Pedro Soto", "pedro.soto@deepsource.cl", Usuario.ADMIN, "Administrador de sistemas", null);
    }

    private void crearSiNoExiste(String nombre, String correo, String perfil, String cargo, Integer liderId) {
        if (usuarioRepository.findByCorreo(correo).isEmpty()) {
            usuarioRepository.save(new Usuario(null, nombre, correo, usuarioService.cifrar("horas123"), perfil, cargo, liderId));
            System.out.println("Datos de prueba: " + nombre + " (" + perfil + ") creado con la clave horas123");
        }
    }
}
