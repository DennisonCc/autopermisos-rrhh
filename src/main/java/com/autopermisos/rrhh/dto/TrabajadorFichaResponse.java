package com.autopermisos.rrhh.dto;

import java.time.LocalDate;

import com.autopermisos.rrhh.domain.Trabajador;

public record TrabajadorFichaResponse(
        String trabajadorIdExterno,
        String identificacion,
        String nombreCompleto,
        String empresaActualCodigo,
        String empresaActualNombre,
        String areaActualCodigo,
        String areaActualNombre,
        LocalDate fechaIngreso,
        int antiguedadMeses,
        String areaProcedenciaCodigo,
        String areaProcedenciaNombre,
        boolean datosCompletos,
        String mensajeValidacion) {

    public static TrabajadorFichaResponse desde(Trabajador trabajador, int antiguedadMeses) {
        boolean datosCompletos = trabajador.tieneAreaProcedencia() && trabajador.getFechaIngreso() != null;
        String mensaje = datosCompletos
                ? null
                : "Falta el área de procedencia del trabajador; RRHH debe validarla antes de emitir.";
        return new TrabajadorFichaResponse(
                trabajador.getTrabajadorIdExterno(),
                trabajador.getIdentificacion(),
                trabajador.getNombreCompleto(),
                trabajador.getEmpresaActualCodigo(),
                trabajador.getEmpresaActualNombre(),
                trabajador.getAreaActualCodigo(),
                trabajador.getAreaActualNombre(),
                trabajador.getFechaIngreso(),
                antiguedadMeses,
                trabajador.getAreaProcedenciaCodigo(),
                trabajador.getAreaProcedenciaNombre(),
                datosCompletos,
                mensaje);
    }
}
