package com.autopermisos.rrhh.dto;

import com.autopermisos.rrhh.domain.Trabajador;

public record TrabajadorResumenResponse(
        String trabajadorIdExterno,
        String identificacion,
        String nombreCompleto,
        String empresaActualNombre,
        String areaActualNombre) {

    public static TrabajadorResumenResponse desde(Trabajador trabajador) {
        return new TrabajadorResumenResponse(
                trabajador.getTrabajadorIdExterno(),
                trabajador.getIdentificacion(),
                trabajador.getNombreCompleto(),
                trabajador.getEmpresaActualNombre(),
                trabajador.getAreaActualNombre());
    }
}
