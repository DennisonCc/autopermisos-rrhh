package com.autopermisos.rrhh.dto;

import java.time.Instant;
import java.time.LocalDate;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.domain.Permiso;

public record PermisoResponse(
        Long id,
        String trabajadorIdExterno,
        String nombreTrabajador,
        String empresaActualCodigo,
        String areaActualCodigo,
        LocalDate fechaIngreso,
        String areaProcedenciaCodigo,
        EstadoPermiso estado,
        Instant fechaCreacion,
        Instant fechaHoraEmision,
        Long version) {

    public static PermisoResponse desde(Permiso permiso) {
        return new PermisoResponse(
                permiso.getId(),
                permiso.getTrabajadorIdExterno(),
                permiso.getNombreTrabajador(),
                permiso.getEmpresaActualCodigo(),
                permiso.getAreaActualCodigo(),
                permiso.getFechaIngreso(),
                permiso.getAreaProcedenciaCodigo(),
                permiso.getEstado(),
                permiso.getFechaCreacion(),
                permiso.getFechaHoraEmision(),
                permiso.getVersion());
    }
}
