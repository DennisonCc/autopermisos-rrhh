package com.autopermisos.rrhh.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.autopermisos.rrhh.dto.TrabajadorFichaResponse;
import com.autopermisos.rrhh.dto.TrabajadorResumenResponse;
import com.autopermisos.rrhh.exception.RecursoNoEncontradoException;
import com.autopermisos.rrhh.service.TrabajadorService;

@Controller
@RequestMapping("/trabajadores")
public class TrabajadorWebController {

    private final TrabajadorService trabajadorService;

    public TrabajadorWebController(TrabajadorService trabajadorService) {
        this.trabajadorService = trabajadorService;
    }

    @GetMapping
    public String buscar(@RequestParam(name = "q", required = false) String q, Model model) {
        List<TrabajadorResumenResponse> resultados = List.of();
        String mensaje = null;
        if (StringUtils.hasText(q)) {
            resultados = trabajadorService.buscar(q);
            if (resultados.isEmpty()) {
                mensaje = "No se encontraron trabajadores para el criterio ingresado.";
            }
        }
        model.addAttribute("q", q);
        model.addAttribute("resultados", resultados);
        model.addAttribute("mensaje", mensaje);
        return "trabajadores/buscar";
    }

    @GetMapping("/{idExterno}")
    public String ficha(@PathVariable String idExterno, Model model) {
        try {
            TrabajadorFichaResponse ficha = trabajadorService.consultarFicha(idExterno);
            model.addAttribute("ficha", ficha);
            return "trabajadores/ficha";
        } catch (RecursoNoEncontradoException e) {
            model.addAttribute("q", idExterno);
            model.addAttribute("resultados", List.of());
            model.addAttribute("mensaje", "No se encontró el trabajador solicitado.");
            return "trabajadores/buscar";
        }
    }
}
