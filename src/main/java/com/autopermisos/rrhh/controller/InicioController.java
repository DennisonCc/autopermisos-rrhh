package com.autopermisos.rrhh.controller;

import com.autopermisos.rrhh.service.PermisoService;
import com.autopermisos.rrhh.trabajadores.TrabajadorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {
    private final TrabajadorService trabajadores;
    private final PermisoService permisos;

    public InicioController(TrabajadorService trabajadores, PermisoService permisos) {
        this.trabajadores = trabajadores;
        this.permisos = permisos;
    }

    @GetMapping("/inicio")
    String inicio(Model model) {
        model.addAttribute("resumen", trabajadores.resumen());
        model.addAttribute("borradores", permisos.contarBorradores());
        return "inicio";
    }
}
