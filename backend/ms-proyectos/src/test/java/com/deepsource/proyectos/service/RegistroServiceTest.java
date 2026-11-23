package com.deepsource.proyectos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.deepsource.proyectos.model.Registro;
import com.deepsource.proyectos.repository.RegistroRepository;

//Este es el bloque de las pruebas de los registros de horas
@ExtendWith(MockitoExtension.class)
class RegistroServiceTest {

    @Mock
    private RegistroRepository registroRepository;

    @InjectMocks
    private RegistroService service;

    //Este es el bloque que arma un registro de prueba
    private Registro registro(Integer id, String fecha) {
        return new Registro(id, 1, 1, 2, fecha, 90, "REGULAR", null);
    }

    //Este es el bloque de la prueba que filtra por persona y fechas
    @Test
    void buscarFiltraPorPersonaYFechas() {
        when(registroRepository.findByUsuarioId(1)).thenReturn(List.of(
            registro(1, "2026-11-20"), registro(2, "2026-11-23"), registro(3, "2026-11-25")));

        List<Registro> resultado = service.buscar(1, "2026-11-21", "2026-11-24");

        assertEquals(1, resultado.size());
        assertEquals("2026-11-23", resultado.get(0).getFecha());
    }

    //Este es el bloque de la prueba sin filtros
    @Test
    void buscarSinFiltrosDevuelveTodos() {
        when(registroRepository.findAll()).thenReturn(List.of(
            registro(1, "2026-11-20"), registro(2, "2026-11-23"), registro(3, "2026-11-25")));

        assertEquals(3, service.buscar(null, null, null).size());
    }

    //Este es el bloque de la prueba de crear un registro
    @Test
    void guardarRegistroLoDevuelveConId() {
        when(registroRepository.save(any(Registro.class))).thenAnswer(i -> {
            Registro guardado = i.getArgument(0);
            guardado.setId(10);
            return guardado;
        });

        assertEquals(10, service.save(registro(null, "2026-11-23")).getId());
    }

    //Este es el bloque de la prueba de actualizar un registro que no existe
    @Test
    void actualizarRegistroQueNoExisteDevuelveNull() {
        when(registroRepository.existsById(99)).thenReturn(false);

        assertNull(service.update(99, registro(null, "2026-11-23")));
    }

    //Este es el bloque de la prueba que revisa que al actualizar se mantenga el id
    @Test
    void actualizarConservaElId() {
        when(registroRepository.existsById(5)).thenReturn(true);
        when(registroRepository.save(any(Registro.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals(5, service.update(5, registro(null, "2026-11-23")).getId());
    }
}
