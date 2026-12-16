package com.autopermisos.rrhh.dto;

import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

public record PermisoRequest(
        @NotBlank(message = "El identificador del trabajador es obligatorio")
        @Size(max = 50, message = "El identificador del trabajador no puede superar 50 caracteres")
        @Schema(example = "T-00888")
        String trabajadorIdExterno,

        @NotBlank(message = "El nombre del trabajador es obligatorio")
        @Size(max = 150, message = "El nombre del trabajador no puede superar 150 caracteres")
        @Schema(example = "Elena Torres")
        String nombreTrabajador,

        @NotBlank(message = "La empresa actual es obligatoria")
        @Size(max = 20, message = "La empresa actual no puede superar 20 caracteres")
        @Schema(example = "EMP-02")
        String empresaActualCodigo,

        @NotBlank(message = "El área actual es obligatoria")
        @Size(max = 20, message = "El área actual no puede superar 20 caracteres")
        @Schema(example = "AREA-OPE")
        String areaActualCodigo,

        @NotNull(message = "La fecha de ingreso es obligatoria")
        @PastOrPresent(message = "La fecha de ingreso no puede ser futura")
        @Schema(example = "2020-05-20")
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaIngreso,

        @Size(max = 20, message = "El área de procedencia no puede superar 20 caracteres")
        @Schema(example = "AREA-ADM")
        String areaProcedenciaCodigo) {
}
