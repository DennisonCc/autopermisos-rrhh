package com.autopermisos.rrhh.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.autopermisos.rrhh.domain.Permiso;
import com.autopermisos.rrhh.dto.PermisoRequest;
import com.autopermisos.rrhh.dto.PermisoResponse;
import com.autopermisos.rrhh.service.DocumentoService;
import com.autopermisos.rrhh.service.PermisoService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Permisos", description = "Gestión de solicitudes de permiso laboral")
@RestController
@RequestMapping("/api/v1/permisos")
public class PermisoController {

    private final PermisoService permisoService;
    private final DocumentoService documentoService;

    public PermisoController(PermisoService permisoService, DocumentoService documentoService) {
        this.permisoService = permisoService;
        this.documentoService = documentoService;
    }

    @Operation(summary = "Lista los permisos registrados")
    @GetMapping
    public List<PermisoResponse> listar() {
        return permisoService.listar();
    }

    @Operation(summary = "Consulta un permiso por su identificador")
    @GetMapping("/{id}")
    public PermisoResponse obtener(@PathVariable Long id) {
        return permisoService.obtener(id);
    }

    @Operation(summary = "Crea un permiso en estado BORRADOR")
    @PostMapping
    public ResponseEntity<PermisoResponse> crear(@Valid @RequestBody PermisoRequest solicitud) {
        PermisoResponse creado = permisoService.crear(solicitud);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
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

    @Operation(summary = "Prepara un permiso desde un trabajador y aplica la regla de asignación")
    @PostMapping("/preparar")
    public ResponseEntity<PermisoResponse> preparar(@RequestBody Map<String, String> body, Principal principal) {
        String trabajadorIdExterno = body.get("trabajadorIdExterno");
        String usuario = principal != null ? principal.getName() : "api";
        Permiso permiso = permisoService.prepararDesdeTrabajador(trabajadorIdExterno, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(PermisoResponse.desde(permiso));
    }

    @Operation(summary = "Confirma la emisión de un permiso en revisión")
    @PostMapping("/{id}/confirmacion")
    public PermisoResponse confirmar(@PathVariable Long id, Principal principal) {
        String usuario = principal != null ? principal.getName() : "api";
        return PermisoResponse.desde(permisoService.confirmar(id, usuario));
    }

    @Operation(summary = "Genera el PDF de un permiso emitido")
    @GetMapping(value = "/{id}/pdf", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        byte[] pdf = documentoService.generarPdfPermiso(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=permiso-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
