package com.deepsource.proyectos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.deepsource.proyectos.exception.ConflictoException;
import com.deepsource.proyectos.model.Tarea;
import com.deepsource.proyectos.repository.RegistroRepository;
import com.deepsource.proyectos.repository.TareaRepository;

//Este es el bloque de las pruebas de las tareas
@ExtendWith(MockitoExtension.class)
class TareaServiceTest {

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private RegistroRepository registroRepository;

    @InjectMocks
    private TareaService service;

    //Este es el bloque que arma una tarea de prueba
    private Tarea tarea(Integer usuarioId, String estado) {
        return new Tarea(7, 1, "Migrar endpoints a v2", estado, false, usuarioId);
    }

    //Este es el bloque de la prueba de tomar una tarea libre
    @Test
    void tomarTareaLibreLeAsignaElUsuario() {
        when(tareaRepository.findById(7)).thenReturn(Optional.of(tarea(null, "TODO")));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals(1, service.tomar(7, 1).getUsuarioId());
    }

    //Este es el bloque de la prueba de tomar una tarea en Backlog
    @Test
    void tomarTareaEnBacklogLaPasaATodo() {
        when(tareaRepository.findById(7)).thenReturn(Optional.of(tarea(null, "BACKLOG")));
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(i -> i.getArgument(0));

        assertEquals("TODO", service.tomar(7, 1).getEstado());
    }

    //Este es el bloque de la prueba de tomar una tarea que ya tiene dueño
    @Test
    void tomarTareaConDuenoLanzaConflicto() {
        when(tareaRepository.findById(7)).thenReturn(Optional.of(tarea(3, "TODO")));

        assertThrows(ConflictoException.class, () -> service.tomar(7, 1));
    }

    //Este es el bloque de la prueba de una tarea nueva sin estado
    @Test
    void tareaNuevaSinEstadoQuedaEnTodo() {
        when(tareaRepository.save(any(Tarea.class))).thenAnswer(i -> i.getArgument(0));
        Tarea nueva = new Tarea(null, 1, "Tarea desde la web", null, false, null);

        assertEquals("TODO", service.save(nueva).getEstado());
    }
}
