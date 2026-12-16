package com.autopermisos.rrhh.service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.autopermisos.rrhh.domain.ReglaAsignacion;
import com.autopermisos.rrhh.domain.Trabajador;
import com.autopermisos.rrhh.exception.ValidacionNegocioException;
import com.autopermisos.rrhh.repository.ReglaAsignacionRepository;

@Service
public class ReglaService {

    private final ReglaAsignacionRepository reglaAsignacionRepository;

    public ReglaService(ReglaAsignacionRepository reglaAsignacionRepository) {
        this.reglaAsignacionRepository = reglaAsignacionRepository;
    }

    @Transactional(readOnly = true)
    public ReglaAsignacion resolverPara(Trabajador trabajador, LocalDate fechaReferencia) {
        if (!trabajador.tieneAreaProcedencia()) {
            throw new ValidacionNegocioException(
                    "Falta el área de procedencia del trabajador; RRHH debe validarla antes de emitir.");
        }
        if (trabajador.getFechaIngreso() == null) {
            throw new ValidacionNegocioException(
                    "Falta la fecha de ingreso del trabajador; no se puede calcular la antigüedad.");
        }
        if (trabajador.getFechaIngreso().isAfter(fechaReferencia)) {
            throw new ValidacionNegocioException(
                    "La fecha de ingreso del trabajador no puede ser futura.");
        }

        int antiguedadMeses = trabajador.calcularAntiguedadMeses(fechaReferencia);
        List<ReglaAsignacion> candidatas = reglaAsignacionRepository.findByActivaTrue().stream()
                .filter(regla -> regla.aplicaA(
                        trabajador.getEmpresaActualCodigo(),
                        trabajador.getAreaProcedenciaCodigo(),
                        antiguedadMeses,
                        fechaReferencia))
                .sorted(Comparator
                        .comparing(ReglaAsignacion::getPrioridad).reversed()
                        .thenComparing(ReglaAsignacion::getVersionRegla, Comparator.reverseOrder()))
                .toList();

        if (candidatas.isEmpty()) {
            throw new ValidacionNegocioException(
                    "No existe una regla configurada para la combinación empresa/área de procedencia/antigüedad.");
        }

        ReglaAsignacion seleccionada = candidatas.get(0);
        boolean ambigua = candidatas.stream()
                .skip(1)
                .anyMatch(otra -> otra.getPrioridad().equals(seleccionada.getPrioridad()));
        if (ambigua) {
            throw new ValidacionNegocioException(
                    "Existe más de una regla aplicable con la misma prioridad; revise la configuración de reglas.");
        }

        if (seleccionada.getFormatosOrdenados().size() != 3) {
            throw new ValidacionNegocioException(
                    "La regla " + seleccionada.getCodigo() + " no tiene exactamente tres formatos configurados.");
        }

        return seleccionada;
    }
}
