package com.autopermisos.rrhh.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.dto.PermisoRequest;
import com.autopermisos.rrhh.dto.PermisoResponse;
import com.autopermisos.rrhh.service.PermisoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Permisos", description = "Gestión de solicitudes de permiso laboral")
@RestController
@RequestMapping("/api/v1/permisos")
public class PermisoController {

    private final PermisoService permisoService;

    public PermisoController(PermisoService permisoService) {
        this.permisoService = permisoService;
    }

    @Operation(summary = "Lista los permisos, opcionalmente filtrados por estado")
    @GetMapping
    public List<PermisoResponse> listar(@RequestParam(required = false) EstadoPermiso estado) {
        return permisoService.listar(estado);
    }

    @Operation(summary = "Consulta un permiso por su identificador")
    @GetMapping("/{id}")
    public PermisoResponse obtener(@PathVariable Long id) {
        return permisoService.obtener(id);
    }

    @Operation(summary = "Crea un permiso en estado BORRADOR")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Permiso creado en estado BORRADOR",
                headers = @Header(name = "Location", description = "Ruta del permiso creado",
                        schema = @Schema(type = "string", example = "/api/v1/permisos/4")),
                content = @Content(schema = @Schema(implementation = PermisoResponse.class))),
        @ApiResponse(responseCode = "400", description = "Datos de entrada inválidos",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = org.springframework.http.ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<PermisoResponse> crear(@Valid @RequestBody PermisoRequest solicitud) {
        PermisoResponse creado = permisoService.crear(solicitud);
        return ResponseEntity.created(URI.create("/api/v1/permisos/" + creado.id())).body(creado);
    }

    @Operation(summary = "Actualiza un permiso en estado BORRADOR")
    @PutMapping("/{id}")
    public PermisoResponse actualizar(
            @PathVariable Long id,
            @Valid @RequestBody PermisoRequest solicitud) {

        return permisoService.actualizar(id, solicitud);
    }

    @Operation(summary = "Cancela un permiso que aún no ha sido emitido")
    @PatchMapping("/{id}/cancelar")
    public PermisoResponse cancelar(@PathVariable Long id) {
        return permisoService.cancelar(id);
    }
}
