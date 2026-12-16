package com.autopermisos.rrhh.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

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
        Long version,
        String identificacion,
        String empresaActualNombre,
        String areaActualNombre,
        String areaProcedenciaNombre,
        Integer antiguedadMeses,
        String reglaCodigo,
        Integer reglaVersion,
        String usuarioEmisor,
        List<PermisoFormatoResponse> formatos) {

    public static PermisoResponse desde(Permiso permiso) {
        List<PermisoFormatoResponse> formatos = permiso.getFormatosOrdenados().stream()
                .map(PermisoFormatoResponse::desde)
                .toList();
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
                permiso.getVersion(),
                permiso.getIdentificacion(),
                permiso.getEmpresaActualNombre(),
                permiso.getAreaActualNombre(),
                permiso.getAreaProcedenciaNombre(),
                permiso.getAntiguedadMeses(),
                permiso.getReglaCodigo(),
                permiso.getReglaVersion(),
                permiso.getUsuarioEmisor(),
                formatos);
    }
}
