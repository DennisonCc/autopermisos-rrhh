package com.autopermisos.rrhh.controller;

import java.util.Map;
import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.dto.PermisoRequest;
import com.autopermisos.rrhh.exception.RecursoNoEncontradoException;
import com.autopermisos.rrhh.exception.ReglaNegocioException;
import com.autopermisos.rrhh.service.PermisoService;
import com.autopermisos.rrhh.trabajadores.TrabajadorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/permisos")
public class PermisoWebController {
    private final PermisoService permisos;
    private final TrabajadorService trabajadores;

    public PermisoWebController(PermisoService permisos, TrabajadorService trabajadores) {
        this.permisos = permisos;
        this.trabajadores = trabajadores;
    }

    @GetMapping
    String listar(@RequestParam(required = false) EstadoPermiso estado, Model model) {
        model.addAttribute("permisos", permisos.listar(estado));
        model.addAttribute("estados", EstadoPermiso.values());
        model.addAttribute("estado", estado);
        return "permisos/lista";
    }

    @GetMapping("/nuevo")
    String nuevo(@RequestParam(required = false) String trabajador, Model model) {
        PermisoRequest form = new PermisoRequest("", "", "", "", null, "");
        if (trabajador != null) {
            var ficha = trabajadores.obtener(trabajador);
            if (ficha == null) throw new RecursoNoEncontradoException("No se encontró al trabajador seleccionado");
            var t = ficha.trabajador();
            form = new PermisoRequest(t.getId(), t.getNombre(), "", "", t.getFechaIngreso(), "");
            model.addAttribute("aviso", "Datos del trabajador cargados. Complete los códigos de empresa y área antes de guardar.");
        }
        model.addAttribute("solicitud", form);
        return "permisos/formulario";
    }

    @PostMapping
    String crear(@Valid @ModelAttribute("solicitud") PermisoRequest solicitud, BindingResult errores,
            RedirectAttributes flash) {
        if (errores.hasErrors()) return "permisos/formulario";
        var creado = permisos.crear(solicitud);
        flash.addFlashAttribute("mensaje", "Borrador creado correctamente.");
        return "redirect:/permisos/" + creado.id();
    }

    @GetMapping("/{id}")
    String detalle(@PathVariable Long id, Model model) {
        model.addAttribute("permiso", permisos.obtener(id));
        return "permisos/detalle";
    }

    @GetMapping("/{id}/editar")
    String editar(@PathVariable Long id, Model model) {
        var p = permisos.obtener(id);
        if (p.estado() != EstadoPermiso.BORRADOR) throw new ReglaNegocioException("Solo se puede editar un permiso en BORRADOR.");
        model.addAttribute("id", id);
        model.addAttribute("solicitud", new PermisoRequest(p.trabajadorIdExterno(), p.nombreTrabajador(),
                p.empresaActualCodigo(), p.areaActualCodigo(), p.fechaIngreso(), p.areaProcedenciaCodigo()));
        return "permisos/formulario";
    }

    @PostMapping("/{id}")
    String actualizar(@PathVariable Long id, @Valid @ModelAttribute("solicitud") PermisoRequest solicitud,
            BindingResult errores, Model model, RedirectAttributes flash) {
        if (errores.hasErrors()) {
            model.addAttribute("id", id);
            return "permisos/formulario";
        }
        permisos.actualizar(id, solicitud);
        flash.addFlashAttribute("mensaje", "Borrador actualizado correctamente.");
        return "redirect:/permisos/" + id;
    }

    @PostMapping("/{id}/cancelar")
    String cancelar(@PathVariable Long id, RedirectAttributes flash) {
        permisos.cancelar(id);
        flash.addFlashAttribute("mensaje", "Permiso cancelado correctamente.");
        return "redirect:/permisos/" + id;
    }

    @ExceptionHandler({RecursoNoEncontradoException.class, ReglaNegocioException.class})
    ModelAndView error(RuntimeException ex) {
        var vista = new ModelAndView("problema", Map.of("mensajeError", ex.getMessage()));
        vista.setStatus(ex instanceof RecursoNoEncontradoException ? HttpStatus.NOT_FOUND : HttpStatus.CONFLICT);
        return vista;
    }
}
