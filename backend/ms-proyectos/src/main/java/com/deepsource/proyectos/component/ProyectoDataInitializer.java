package com.deepsource.proyectos.component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.deepsource.proyectos.model.Proyecto;
import com.deepsource.proyectos.model.ProyectoUsuario;
import com.deepsource.proyectos.model.Registro;
import com.deepsource.proyectos.model.Tarea;
import com.deepsource.proyectos.repository.ProyectoRepository;
import com.deepsource.proyectos.repository.ProyectoUsuarioRepository;
import com.deepsource.proyectos.repository.RegistroRepository;
import com.deepsource.proyectos.repository.TareaRepository;

//Este es el bloque que carga los proyectos, tareas y horas de prueba la primera vez
@Component
public class ProyectoDataInitializer implements CommandLineRunner {

    @Autowired
    private ProyectoRepository proyectoRepository;

    @Autowired
    private ProyectoUsuarioRepository proyectoUsuarioRepository;

    @Autowired
    private TareaRepository tareaRepository;

    @Autowired
    private RegistroRepository registroRepository;

    @Override
    public void run(String... args) {
        if (proyectoRepository.count() == 0) {
            crearProyectos();
            crearIntegrantes();
            crearTareas();
            crearRegistros();
            System.out.println("Datos de prueba: 7 proyectos, 29 tareas y registros de las últimas 2 semanas");
        }
    }

    //Este es el bloque de los 7 proyectos (todos con Ana, id 2, de líder)
    private void crearProyectos() {
        proyectoRepository.save(new Proyecto(null, "Portal Cliente AFC", "AFC", 2, 35, "EN_CURSO", "2026-12-31", true, "#9B87F5"));
        proyectoRepository.save(new Proyecto(null, "Integraciones Bambú", "Bambú", 2, 20, "EN_CURSO", "2026-11-30", false, "#4FB7A8"));
        proyectoRepository.save(new Proyecto(null, "Soporte ELK 2025-2026", "TGR", 2, 60, "EN_CURSO", "2026-12-31", false, "#E07A97"));
        proyectoRepository.save(new Proyecto(null, "Proyecto Interno", "DeepSource", 2, 1, "EN_CURSO", "2026-12-31", false, "#D9A54A"));
        proyectoRepository.save(new Proyecto(null, "Soporte NewGen", "Vida Cámara", 2, 10, "EN_CURSO", "2027-03-31", false, "#8A93A6"));
        proyectoRepository.save(new Proyecto(null, "Migración SII 2025", "SII", 2, 100, "COMPLETADO", "2026-06-30", false, "#79BEEA"));
        proyectoRepository.save(new Proyecto(null, "App Móvil TPA", "TPA", 2, 70, "RETRASADO", "2026-09-15", false, "#F4869A"));
    }

    //Este es el bloque de quién está en cada proyecto: Luis(1) en todos y los demás en 2 o 3
    private void crearIntegrantes() {
        int[][] filas = {
            {1, 1}, {2, 1}, {3, 1}, {4, 1}, {5, 1}, {6, 1}, {7, 1},
            {1, 3}, {2, 3},
            {1, 4}, {3, 4},
            {2, 5}, {4, 5}, {5, 5},
            {3, 6}, {4, 6},
            {1, 7}, {4, 7}
        };
        for (int[] fila : filas) {
            proyectoUsuarioRepository.save(new ProyectoUsuario(null, fila[0], fila[1]));
        }
    }

    //Este es el bloque de las tareas; usuarioId null quiere decir que está disponible
    private void crearTareas() {
        tarea(1, "Implementar login OAuth", "TODO", true, 1);
        tarea(1, "Pruebas de integración API", "DOING", false, 4);
        tarea(1, "Revisar issues", "DOING", false, 3);
        tarea(1, "Documentar endpoints", "DONE", false, 1);
        tarea(1, "Migrar endpoints a v2", "BACKLOG", false, null);
        tarea(1, "Agregar tipoModalidadPago", "TODO", false, null);
        tarea(1, "Configurar CI/CD en GitLab", "TODO", false, 1);
        tarea(1, "Pruebas de regresión", "DOING", false, 1);
        tarea(2, "Corregir traza SFTP", "DOING", false, 1);
        tarea(2, "Conector de pólizas", "DOING", false, 3);
        tarea(2, "Validar archivos de cobranza", "TODO", false, 5);
        tarea(2, "Monitoreo de colas Kafka", "BACKLOG", false, null);
        tarea(3, "Ajustar índices de Kibana", "DOING", false, 1);
        tarea(3, "Actualizar Elasticsearch a 8.x", "TODO", false, 4);
        tarea(3, "Revisar alertas de disco", "BACKLOG", false, null);
        tarea(4, "Revisión de PR del equipo", "DOING", false, 5);
        tarea(4, "Daily", "DOING", false, 1);
        tarea(4, "Capacitación Kotlin", "TODO", false, 6);
        tarea(5, "Atender tickets de soporte", "DOING", false, 5);
        tarea(5, "Actualizar certificados SSL", "TODO", false, 1);
        tarea(6, "Migrar formularios F29", "DONE", false, 1);
        tarea(6, "Pruebas de carga JMeter", "DONE", false, 1);
        tarea(7, "Pantalla de pagos", "DOING", false, 1);
        tarea(7, "Corregir login en Android 15", "TODO", false, null);
        tarea(3, "Configurar alertas en Grafana", "DOING", false, 6);
        tarea(4, "Actualizar wiki interna", "TODO", false, null);
        tarea(5, "Revisar logs de errores", "BACKLOG", false, null);
        tarea(1, "Pruebas manuales del login", "TODO", false, 7);
        tarea(4, "Ordenar la documentación", "TODO", false, 7);
    }

    private void tarea(Integer proyectoId, String nombre, String estado, boolean urgente, Integer usuarioId) {
        tareaRepository.save(new Tarea(null, proyectoId, nombre, estado, urgente, usuarioId));
    }

    //Este es el bloque de las horas de los últimos 10 días hábiles, siempre en tareas de cada persona
    private void crearRegistros() {
        //Este es el bloque de las tareas abiertas o en curso de cada persona: {tareaId, proyectoId}
        Map<Integer, int[][]> tareasDe = Map.of(
            1, new int[][] {{1, 1}, {9, 2}, {13, 3}, {17, 4}, {20, 5}, {23, 7}, {7, 1}, {8, 1}},
            3, new int[][] {{3, 1}, {10, 2}},
            4, new int[][] {{2, 1}, {14, 3}},
            5, new int[][] {{11, 2}, {16, 4}, {19, 5}},
            6, new int[][] {{18, 4}, {25, 3}}
        );
        int[] totales = {480, 510, 450, 540, 420, 495, 465, 525, 435, 500};

        List<LocalDate> dias = diasHabiles(LocalDate.now(), 10);
        LocalDate hoy = LocalDate.now();

        for (int i = 0; i < dias.size(); i++) {
            LocalDate dia = dias.get(i);
            if (dia.equals(hoy)) {
                continue;
            }
            for (Integer usuarioId : List.of(1, 3, 4, 5, 6)) {
                int[][] tareas = tareasDe.get(usuarioId);
                int total = totales[(i + usuarioId) % totales.length];
                int primero = (total * 2 / 3) / 15 * 15;
                int[] tareaA = tareas[i % tareas.length];
                int[] tareaB = tareas[(i + 1) % tareas.length];
                registro(usuarioId, tareaA, dia, primero, tipoDe(tareaA[0]));
                registro(usuarioId, tareaB, dia, total - primero, tipoDe(tareaB[0]));
            }
        }

        //Este es el bloque de hoy: Luis 5h 30m, Camila 4h, Javiera 3h, y Diego y Matías sin registrar
        if (esHabil(hoy)) {
            registro(1, new int[] {1, 1}, hoy, 240, "REGULAR");
            registro(1, new int[] {9, 2}, hoy, 90, "REGULAR");
            registro(3, new int[] {10, 2}, hoy, 240, "REGULAR");
            registro(5, new int[] {11, 2}, hoy, 180, "REGULAR");
        }
    }

    private void registro(Integer usuarioId, int[] tarea, LocalDate dia, int minutos, String tipo) {
        registroRepository.save(new Registro(null, usuarioId, tarea[1], tarea[0], dia.toString(), minutos, tipo, null));
    }

    //Este es el bloque que dice el tipo de hora: la Daily no se factura
    private String tipoDe(int tareaId) {
        return tareaId == 17 ? "NO_FACTURABLE" : "REGULAR";
    }

    //Este es el bloque que junta los últimos días hábiles, del más antiguo al más nuevo
    private List<LocalDate> diasHabiles(LocalDate hasta, int cantidad) {
        List<LocalDate> dias = new ArrayList<>();
        LocalDate dia = hasta;
        while (dias.size() < cantidad) {
            if (esHabil(dia)) {
                dias.add(0, dia);
            }
            dia = dia.minusDays(1);
        }
        return dias;
    }

    private boolean esHabil(LocalDate dia) {
        return dia.getDayOfWeek() != DayOfWeek.SATURDAY && dia.getDayOfWeek() != DayOfWeek.SUNDAY;
    }
}
