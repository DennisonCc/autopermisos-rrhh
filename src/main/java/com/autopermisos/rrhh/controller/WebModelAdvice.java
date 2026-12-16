package com.autopermisos.rrhh.controller;

import java.security.Principal;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class WebModelAdvice {
    @ModelAttribute
    void usuario(Model model, Principal principal) {
        model.addAttribute("usuarioActual", principal == null ? "" : principal.getName());
    }
}
