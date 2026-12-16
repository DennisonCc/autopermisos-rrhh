package com.autopermisos.rrhh.service;

import java.time.LocalDate;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.autopermisos.rrhh.domain.Trabajador;
import com.autopermisos.rrhh.dto.TrabajadorFichaResponse;
import com.autopermisos.rrhh.dto.TrabajadorResumenResponse;
import com.autopermisos.rrhh.exception.RecursoNoEncontradoException;
import com.autopermisos.rrhh.repository.TrabajadorRepository;

@Service
public class TrabajadorService {

    private final TrabajadorRepository trabajadorRepository;

    public TrabajadorService(TrabajadorRepository trabajadorRepository) {
        this.trabajadorRepository = trabajadorRepository;
    }

    @Transactional(readOnly = true)
    public List<TrabajadorResumenResponse> buscar(String q) {
        if (!StringUtils.hasText(q)) {
            return List.of();
        }
        return trabajadorRepository.buscar(q.trim()).stream()
                .map(TrabajadorResumenResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public TrabajadorFichaResponse consultarFicha(String trabajadorIdExterno) {
        Trabajador trabajador = obtenerPorIdExterno(trabajadorIdExterno);
        int antiguedadMeses = trabajador.calcularAntiguedadMeses(LocalDate.now());
        return TrabajadorFichaResponse.desde(trabajador, antiguedadMeses);
    }

    @Transactional(readOnly = true)
    public Trabajador obtenerPorIdExterno(String trabajadorIdExterno) {
        return trabajadorRepository.findByTrabajadorIdExterno(trabajadorIdExterno)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el trabajador con identificador " + trabajadorIdExterno));
    }
}
