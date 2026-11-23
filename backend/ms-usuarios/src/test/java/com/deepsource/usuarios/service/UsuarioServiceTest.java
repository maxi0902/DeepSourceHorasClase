package com.deepsource.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.deepsource.usuarios.model.Usuario;
import com.deepsource.usuarios.repository.UsuarioRepository;

//Este es el bloque de las pruebas del login
@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioService service;

    //Este es el bloque que arma a Luis con la clave cifrada
    private Usuario luis() {
        String claveCifrada = new BCryptPasswordEncoder().encode("horas123");
        return new Usuario(1, "Luis Gómez", "luis.gomez@deepsource.cl", claveCifrada, "DEV", "Desarrollador", 2);
    }

    //Este es el bloque de la prueba del login correcto
    @Test
    void loginCorrectoDevuelveElUsuario() {
        when(repository.findByCorreo("luis.gomez@deepsource.cl")).thenReturn(Optional.of(luis()));

        Usuario resultado = service.login("luis.gomez@deepsource.cl", "horas123");

        assertNotNull(resultado);
        assertEquals("Luis Gómez", resultado.getNombre());
    }

    //Este es el bloque de la prueba con la clave incorrecta
    @Test
    void loginConClaveIncorrectaDevuelveNull() {
        when(repository.findByCorreo("luis.gomez@deepsource.cl")).thenReturn(Optional.of(luis()));

        assertNull(service.login("luis.gomez@deepsource.cl", "otra"));
    }

    //Este es el bloque de la prueba con un correo que no existe
    @Test
    void loginConCorreoQueNoExisteDevuelveNull() {
        when(repository.findByCorreo("nadie@deepsource.cl")).thenReturn(Optional.empty());

        assertNull(service.login("nadie@deepsource.cl", "horas123"));
    }
}
