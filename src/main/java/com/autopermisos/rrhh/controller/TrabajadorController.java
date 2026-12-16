package com.autopermisos.rrhh.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.autopermisos.rrhh.dto.TrabajadorFichaResponse;
import com.autopermisos.rrhh.dto.TrabajadorResumenResponse;
import com.autopermisos.rrhh.service.TrabajadorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Trabajadores", description = "Consulta de trabajadores para emisión de permisos")
@RestController
@RequestMapping("/api/v1/trabajadores")
public class TrabajadorController {

    private final TrabajadorService trabajadorService;

    public TrabajadorController(TrabajadorService trabajadorService) {
        this.trabajadorService = trabajadorService;
    }

    @Operation(summary = "Busca trabajadores por nombre, identificación o identificador externo")
    @GetMapping
    public List<TrabajadorResumenResponse> buscar(@RequestParam(name = "q", required = false) String q) {
        return trabajadorService.buscar(q);
    }

    @Operation(summary = "Consulta la ficha consolidada de un trabajador")
    @GetMapping("/{idExterno}")
    public TrabajadorFichaResponse ficha(@PathVariable String idExterno) {
        return trabajadorService.consultarFicha(idExterno);
    }
}
