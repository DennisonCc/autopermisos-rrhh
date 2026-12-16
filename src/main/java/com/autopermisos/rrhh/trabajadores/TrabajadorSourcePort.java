package com.autopermisos.rrhh.trabajadores;

import java.util.List;
import java.util.Optional;

/** Contrato sustituible al disponer de la conexión corporativa real. */
public interface TrabajadorSourcePort {
    List<Trabajador> buscar(String criterio);
    Optional<Trabajador> obtener(String id);
    Resumen resumen(java.time.LocalDate fecha);

    record Resumen(long total, long empresas, long incompletos) { }
}
