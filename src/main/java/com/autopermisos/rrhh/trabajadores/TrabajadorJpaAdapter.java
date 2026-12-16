package com.autopermisos.rrhh.trabajadores;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

@Component
public class TrabajadorJpaAdapter implements TrabajadorSourcePort {
    private final TrabajadorRepository repository;

    public TrabajadorJpaAdapter(TrabajadorRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Trabajador> buscar(String criterio) {
        String literal = criterio.replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return repository.buscar(literal, PageRequest.of(0, 50));
    }

    @Override
    public Optional<Trabajador> obtener(String id) {
        return repository.findById(id);
    }

    @Override
    public Resumen resumen(java.time.LocalDate fecha) {
        return new Resumen(repository.count(), repository.contarEmpresas(), repository.contarIncompletos(fecha));
    }
}
