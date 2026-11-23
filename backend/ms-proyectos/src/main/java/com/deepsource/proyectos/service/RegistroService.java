package com.deepsource.proyectos.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.deepsource.proyectos.model.Registro;
import com.deepsource.proyectos.repository.RegistroRepository;

//Este es el bloque del servicio de registros de horas
@Service
public class RegistroService {

    private static final Logger log = LoggerFactory.getLogger(RegistroService.class);

    @Autowired
    private RegistroRepository registroRepository;

    //Este es el bloque que busca registros; los tres filtros son opcionales
    public List<Registro> buscar(Integer usuarioId, String desde, String hasta) {
        List<Registro> todos;
        if (usuarioId != null) {
            todos = registroRepository.findByUsuarioId(usuarioId);
        } else {
            todos = registroRepository.findAll();
        }

        //Este es el bloque que deja solo los que están entre las dos fechas
        List<Registro> resultado = new ArrayList<>();
        for (Registro registro : todos) {
            boolean despuesDeDesde = desde == null || registro.getFecha().compareTo(desde) >= 0;
            boolean antesDeHasta = hasta == null || registro.getFecha().compareTo(hasta) <= 0;
            if (despuesDeDesde && antesDeHasta) {
                resultado.add(registro);
            }
        }

        resultado.sort(Comparator.comparing(Registro::getFecha).thenComparing(Registro::getId));
        return resultado;
    }

    //Este es el bloque que guarda un registro nuevo
    public Registro save(Registro registro) {
        log.info("Guardando {} minutos del usuario {} el {}", registro.getMinutos(), registro.getUsuarioId(), registro.getFecha());
        return registroRepository.save(registro);
    }

    //Este es el bloque que corrige un registro, o devuelve null si no existe
    public Registro update(Integer id, Registro registro) {
        if (!registroRepository.existsById(id)) {
            return null;
        }
        registro.setId(id);
        log.info("Corrigiendo el registro {}", id);
        return registroRepository.save(registro);
    }

    //Este es el bloque que borra un registro
    public boolean delete(Integer id) {
        if (!registroRepository.existsById(id)) {
            return false;
        }
        registroRepository.deleteById(id);
        log.info("Registro {} eliminado", id);
        return true;
    }
}
