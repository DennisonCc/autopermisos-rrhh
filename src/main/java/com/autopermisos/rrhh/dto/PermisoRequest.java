package com.autopermisos.rrhh.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record PermisoRequest(
        @NotBlank(message = "El identificador del trabajador es obligatorio")
        @Size(max = 50, message = "El identificador del trabajador no puede superar 50 caracteres")
        String trabajadorIdExterno,

        @NotBlank(message = "El nombre del trabajador es obligatorio")
        @Size(max = 150, message = "El nombre del trabajador no puede superar 150 caracteres")
        String nombreTrabajador,

        @NotBlank(message = "La empresa actual es obligatoria")
        @Size(max = 20, message = "La empresa actual no puede superar 20 caracteres")
        String empresaActualCodigo,

        @NotBlank(message = "El área actual es obligatoria")
        @Size(max = 20, message = "El área actual no puede superar 20 caracteres")
        String areaActualCodigo,

        @NotNull(message = "La fecha de ingreso es obligatoria")
        @PastOrPresent(message = "La fecha de ingreso no puede ser futura")
        LocalDate fechaIngreso,

        @Size(max = 20, message = "El área de procedencia no puede superar 20 caracteres")
        String areaProcedenciaCodigo) {
}
