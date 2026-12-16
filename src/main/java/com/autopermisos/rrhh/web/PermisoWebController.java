package com.autopermisos.rrhh.web;

import java.security.Principal;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.autopermisos.rrhh.domain.Permiso;
import com.autopermisos.rrhh.exception.ReglaNegocioException;
import com.autopermisos.rrhh.exception.ValidacionNegocioException;
import com.autopermisos.rrhh.service.DocumentoService;
import com.autopermisos.rrhh.service.PermisoService;

@Controller
@RequestMapping("/permisos")
public class PermisoWebController {

    private final PermisoService permisoService;
    private final DocumentoService documentoService;

    public PermisoWebController(PermisoService permisoService, DocumentoService documentoService) {
        this.permisoService = permisoService;
        this.documentoService = documentoService;
    }

    @PostMapping("/preparar")
    public String preparar(@RequestParam("trabajadorIdExterno") String trabajadorIdExterno,
                           Principal principal,
                           RedirectAttributes redirectAttributes) {
        try {
            Permiso permiso = permisoService.prepararDesdeTrabajador(trabajadorIdExterno, principal.getName());
            return "redirect:/permisos/" + permiso.getId() + "/revision";
        } catch (ValidacionNegocioException | ReglaNegocioException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/trabajadores/" + trabajadorIdExterno;
        }
    }

    @GetMapping("/{id}/revision")
    public String revision(@PathVariable Long id, Model model) {
        Permiso permiso = permisoService.obtenerEntidad(id);
        model.addAttribute("permiso", permiso);
        model.addAttribute("formatos", permiso.getFormatosOrdenados());
        return "permisos/revision";
    }

    @PostMapping("/{id}/confirmar")
    public String confirmar(@PathVariable Long id,
                            Principal principal,
                            RedirectAttributes redirectAttributes) {
        try {
            permisoService.confirmar(id, principal.getName());
            redirectAttributes.addFlashAttribute("exito", "El permiso fue emitido correctamente.");
            return "redirect:/permisos/" + id + "/revision";
        } catch (ReglaNegocioException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/permisos/" + id + "/revision";
        }
    }

    @PostMapping("/{id}/cancelar")
    public String cancelar(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            permisoService.cancelar(id);
            redirectAttributes.addFlashAttribute("exito", "El permiso fue cancelado.");
            return "redirect:/permisos/" + id + "/revision";
        } catch (ReglaNegocioException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/permisos/" + id + "/revision";
        }
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        byte[] pdf = documentoService.generarPdfPermiso(id);
        String nombreArchivo = "permiso-" + id + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + nombreArchivo)
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
