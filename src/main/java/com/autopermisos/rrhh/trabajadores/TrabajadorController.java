package com.autopermisos.rrhh.trabajadores;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class TrabajadorController {
    private final TrabajadorService service;
    public TrabajadorController(TrabajadorService service) {
        this.service = service;
    }

    @GetMapping("/")
    String inicio() { return "redirect:/inicio"; }

    @GetMapping("/login")
    String login() { return "login"; }

    @GetMapping("/trabajadores")
    String buscar(@RequestParam(required = false) String q, Model model, HttpServletResponse response) {
        model.addAttribute("q", q == null ? "" : q.strip());
        model.addAttribute("buscado", q != null);
        if (q != null && (q.isBlank() || q.strip().length() > 100)) {
            model.addAttribute("error", "Ingrese un nombre o identificación de hasta 100 caracteres.");
        } else if (q != null) {
            try {
                model.addAttribute("resultados", service.buscar(q));
            } catch (DataAccessException ex) {
                response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
                model.addAttribute("error", "La fuente de trabajadores no está disponible. Intente nuevamente.");
            }
        }
        return "trabajadores/busqueda";
    }

    @GetMapping("/trabajadores/{id}")
    String ficha(@PathVariable String id, Model model, HttpServletResponse response) {
        try {
            var ficha = service.obtener(id);
            if (ficha == null) {
                response.setStatus(HttpStatus.NOT_FOUND.value());
                model.addAttribute("error", "Trabajador no encontrado. Verifique los datos ingresados.");
            } else {
                model.addAttribute("ficha", ficha);
            }
        } catch (DataAccessException ex) {
            response.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
            model.addAttribute("error", "La fuente de trabajadores no está disponible. Intente nuevamente.");
        }
        return "trabajadores/ficha";
    }
}
