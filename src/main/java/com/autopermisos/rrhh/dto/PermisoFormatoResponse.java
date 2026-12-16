package com.autopermisos.rrhh.dto;

import com.autopermisos.rrhh.domain.PermisoFormato;

public record PermisoFormatoResponse(
        String formatoCodigo,
        String formatoNombre,
        Integer orden,
        String nombreTrabajador,
        String areaActual,
        String fechaEmisionTexto) {

    public static PermisoFormatoResponse desde(PermisoFormato formato) {
        return new PermisoFormatoResponse(
                formato.getFormatoCodigo(),
                formato.getFormatoNombre(),
                formato.getOrden(),
                formato.getNombreTrabajador(),
                formato.getAreaActual(),
                formato.getFechaEmisionTexto());
    }
}
