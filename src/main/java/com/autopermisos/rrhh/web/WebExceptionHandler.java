package com.autopermisos.rrhh.web;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import com.autopermisos.rrhh.exception.RecursoNoEncontradoException;
import com.autopermisos.rrhh.exception.ReglaNegocioException;
import com.autopermisos.rrhh.exception.ValidacionNegocioException;

@ControllerAdvice(basePackages = "com.autopermisos.rrhh.web")
public class WebExceptionHandler {

    @ExceptionHandler(RecursoNoEncontradoException.class)
    public String noEncontrado(RecursoNoEncontradoException ex, Model model) {
        model.addAttribute("mensaje", ex.getMessage());
        model.addAttribute("q", "");
        model.addAttribute("resultados", java.util.List.of());
        return "trabajadores/buscar";
    }

    @ExceptionHandler({ReglaNegocioException.class, ValidacionNegocioException.class})
    public String reglaNegocio(RuntimeException ex, Model model) {
        model.addAttribute("error", ex.getMessage());
        model.addAttribute("q", "");
        model.addAttribute("resultados", java.util.List.of());
        return "trabajadores/buscar";
    }
}
