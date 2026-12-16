package com.autopermisos.rrhh.trabajadores;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TrabajadorService {
    private final TrabajadorSourcePort source;
    private final Clock clock;

    @org.springframework.beans.factory.annotation.Autowired
    public TrabajadorService(TrabajadorSourcePort source) {
        this(source, Clock.system(ZoneId.of("America/Guayaquil")));
    }

    TrabajadorService(TrabajadorSourcePort source, Clock clock) {
        this.source = source;
        this.clock = clock;
    }

    public List<Trabajador> buscar(String criterio) {
        if (criterio == null || criterio.isBlank() || criterio.strip().length() > 100) {
            return List.of();
        }
        return source.buscar(criterio.strip());
    }

    public Ficha obtener(String id) {
        return source.obtener(id).map(this::ficha).orElse(null);
    }

    public TrabajadorSourcePort.Resumen resumen() {
        return source.resumen(LocalDate.now(clock));
    }

    private Ficha ficha(Trabajador trabajador) {
        List<String> faltantes = new ArrayList<>();
        if (vacio(trabajador.getEmpresa())) faltantes.add("Empresa actual");
        if (vacio(trabajador.getArea())) faltantes.add("Área actual");
        if (vacio(trabajador.getAreaProcedencia())) faltantes.add("Área de procedencia");
        LocalDate ingreso = trabajador.getFechaIngreso();
        String antiguedad = "No disponible";
        if (ingreso == null) {
            faltantes.add("Fecha de ingreso original");
        } else if (ingreso.isAfter(LocalDate.now(clock))) {
            faltantes.add("Fecha de ingreso válida (no futura)");
        } else {
            Period periodo = Period.between(ingreso, LocalDate.now(clock));
            antiguedad = periodo.getYears() + " años y " + periodo.getMonths() + " meses";
        }
        return new Ficha(trabajador, antiguedad, List.copyOf(faltantes));
    }

    private boolean vacio(String texto) { return texto == null || texto.isBlank(); }

    public record Ficha(Trabajador trabajador, String antiguedad, List<String> faltantes) { }
}
