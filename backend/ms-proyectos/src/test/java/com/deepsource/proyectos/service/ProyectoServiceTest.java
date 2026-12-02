package com.deepsource.proyectos.service;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.deepsource.proyectos.exception.ConflictoException;
import com.deepsource.proyectos.model.Tarea;
import com.deepsource.proyectos.repository.ProyectoRepository;
import com.deepsource.proyectos.repository.ProyectoUsuarioRepository;
import com.deepsource.proyectos.repository.RegistroRepository;
import com.deepsource.proyectos.repository.TareaRepository;

//Este es el bloque de las pruebas de los proyectos
@ExtendWith(MockitoExtension.class)
class ProyectoServiceTest {

    @Mock
    private ProyectoRepository proyectoRepository;

    @Mock
    private ProyectoUsuarioRepository proyectoUsuarioRepository;

    @Mock
    private TareaRepository tareaRepository;

    @Mock
    private RegistroRepository registroRepository;

    @InjectMocks
    private ProyectoService service;

    //Este es el bloque de la prueba de borrar un proyecto con horas
    @Test
    void borrarProyectoConHorasLanzaConflicto() {
        when(registroRepository.existsByProyectoId(1)).thenReturn(true);

        assertThrows(ConflictoException.class, () -> service.delete(1));
        verify(proyectoRepository, never()).deleteById(1);
    }

    //Este es el bloque de la prueba de quitar a una persona de un proyecto
    @Test
    void quitarIntegranteLiberaSusTareas() {
        Tarea suya = new Tarea(9, 1, "Corregir traza SFTP", "DOING", false, 3);
        when(tareaRepository.findByProyectoIdAndUsuarioId(1, 3)).thenReturn(List.of(suya));

        service.quitar(1, 3);

        ArgumentCaptor<Tarea> guardada = ArgumentCaptor.forClass(Tarea.class);
        verify(tareaRepository).save(guardada.capture());
        assertNull(guardada.getValue().getUsuarioId());
    }
}
