package com.deepsource.usuarios.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.deepsource.usuarios.exception.CodigoInvalidoException;
import com.deepsource.usuarios.exception.CorreoDuplicadoException;
import com.deepsource.usuarios.exception.NoEncontradoException;
import com.deepsource.usuarios.exception.UsuarioException;
import com.deepsource.usuarios.model.Usuario;
import com.deepsource.usuarios.repository.UsuarioRepository;

//Este es el bloque de las pruebas del servicio de usuarios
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

    //Este es el bloque que hace que save devuelva lo mismo que recibe
    private void saveDevuelveLoMismo() {
        when(repository.save(any(Usuario.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    void loginCorrectoDevuelveElUsuario() {
        when(repository.findByCorreo("luis.gomez@deepsource.cl")).thenReturn(Optional.of(luis()));

        Usuario resultado = service.login("luis.gomez@deepsource.cl", "horas123");

        assertNotNull(resultado);
        assertEquals("Luis Gómez", resultado.getNombre());
    }

    @Test
    void loginConClaveIncorrectaDevuelveNull() {
        when(repository.findByCorreo("luis.gomez@deepsource.cl")).thenReturn(Optional.of(luis()));

        assertNull(service.login("luis.gomez@deepsource.cl", "otra"));
    }

    @Test
    void loginConCorreoQueNoExisteDevuelveNull() {
        when(repository.findByCorreo("nadie@deepsource.cl")).thenReturn(Optional.empty());

        assertNull(service.login("nadie@deepsource.cl", "horas123"));
    }

    //Este es el bloque de las pruebas del registro
    @Test
    void registrarCreaUnPracticanteConLaClaveCifrada() {
        when(repository.findByCorreo("nueva@deepsource.cl")).thenReturn(Optional.empty());
        saveDevuelveLoMismo();

        Usuario nuevo = service.registrar(" Nueva Persona ", " Nueva@DeepSource.cl ", "clave123", "QA");

        assertEquals("nueva@deepsource.cl", nuevo.getCorreo());
        assertEquals("Nueva Persona", nuevo.getNombre());
        assertEquals(Usuario.PRACTICANTE, nuevo.getPerfil());
        assertTrue(new BCryptPasswordEncoder().matches("clave123", nuevo.getClave()));
    }

    @Test
    void registrarConCorreoRepetidoLanza409() {
        when(repository.findByCorreo("luis.gomez@deepsource.cl")).thenReturn(Optional.of(luis()));

        UsuarioException ex = assertThrows(CorreoDuplicadoException.class,
            () -> service.registrar("Otro Luis", "luis.gomez@deepsource.cl", "clave123", "Dev"));

        assertEquals(HttpStatus.CONFLICT, ex.getEstado());
        verify(repository, never()).save(any());
    }

    //Este es el bloque de las pruebas del perfil y del rol
    @Test
    void actualizarPerfilCambiaNombreYCargo() {
        when(repository.findById(1)).thenReturn(Optional.of(luis()));
        saveDevuelveLoMismo();

        Usuario resultado = service.actualizarPerfil(1, "Luis A. Gómez", "Tech Lead");

        assertEquals("Luis A. Gómez", resultado.getNombre());
        assertEquals("Tech Lead", resultado.getCargo());
    }

    @Test
    void actualizarUnUsuarioQueNoExisteLanza404() {
        when(repository.findById(99)).thenReturn(Optional.empty());

        UsuarioException ex = assertThrows(NoEncontradoException.class,
            () -> service.actualizarPerfil(99, "X", "Y"));

        assertEquals(HttpStatus.NOT_FOUND, ex.getEstado());
    }

    @Test
    void cambiarRolGuardaElRolNuevo() {
        when(repository.findById(1)).thenReturn(Optional.of(luis()));
        saveDevuelveLoMismo();

        assertEquals(Usuario.LEADER, service.cambiarRol(1, Usuario.LEADER).getPerfil());
    }

    @Test
    void eliminarBorraAlUsuario() {
        Usuario luis = luis();
        when(repository.findById(1)).thenReturn(Optional.of(luis));

        service.eliminar(1);

        verify(repository).delete(luis);
    }

    //Este es el bloque de las pruebas de recuperar la contraseña
    @Test
    void generarCodigoGuardaUnCodigoDe6NumerosQueVenceDespues() {
        Usuario luis = luis();
        when(repository.findByCorreo("luis.gomez@deepsource.cl")).thenReturn(Optional.of(luis));

        String codigo = service.generarCodigo("luis.gomez@deepsource.cl");

        assertTrue(codigo.matches("\\d{6}"));
        assertEquals(codigo, luis.getCodigoRecuperacion());
        assertTrue(luis.getCodigoVence() > System.currentTimeMillis());
    }

    @Test
    void generarCodigoParaUnCorreoQueNoExisteLanza404() {
        when(repository.findByCorreo("nadie@deepsource.cl")).thenReturn(Optional.empty());

        assertThrows(NoEncontradoException.class, () -> service.generarCodigo("nadie@deepsource.cl"));
    }

    @Test
    void restablecerConElCodigoCorrectoCambiaLaClaveYBorraElCodigo() {
        Usuario luis = luis();
        luis.setCodigoRecuperacion("123456");
        luis.setCodigoVence(System.currentTimeMillis() + 60_000);
        when(repository.findByCorreo("luis.gomez@deepsource.cl")).thenReturn(Optional.of(luis));

        service.restablecerClave("luis.gomez@deepsource.cl", "123456", "nueva123");

        assertTrue(new BCryptPasswordEncoder().matches("nueva123", luis.getClave()));
        assertNull(luis.getCodigoRecuperacion());
    }

    @Test
    void restablecerConCodigoIncorrectoLanza400() {
        Usuario luis = luis();
        luis.setCodigoRecuperacion("123456");
        luis.setCodigoVence(System.currentTimeMillis() + 60_000);
        when(repository.findByCorreo("luis.gomez@deepsource.cl")).thenReturn(Optional.of(luis));

        UsuarioException ex = assertThrows(CodigoInvalidoException.class,
            () -> service.restablecerClave("luis.gomez@deepsource.cl", "000000", "nueva123"));

        assertEquals(HttpStatus.BAD_REQUEST, ex.getEstado());
    }

    @Test
    void restablecerConCodigoVencidoLanza400() {
        Usuario luis = luis();
        luis.setCodigoRecuperacion("123456");
        luis.setCodigoVence(System.currentTimeMillis() - 1);
        when(repository.findByCorreo("luis.gomez@deepsource.cl")).thenReturn(Optional.of(luis));

        assertThrows(CodigoInvalidoException.class,
            () -> service.restablecerClave("luis.gomez@deepsource.cl", "123456", "nueva123"));
        verify(repository, never()).save(any());
    }
}
