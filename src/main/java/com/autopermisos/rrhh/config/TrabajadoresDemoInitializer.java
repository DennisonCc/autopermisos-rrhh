package com.autopermisos.rrhh.config;

import java.time.LocalDate;
import java.util.List;
import com.autopermisos.rrhh.trabajadores.Trabajador;
import com.autopermisos.rrhh.trabajadores.TrabajadorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile({"dev", "local"})
public class TrabajadoresDemoInitializer {
    @Bean
    CommandLineRunner trabajadoresDemo(TrabajadorRepository repository) {
        return args -> {
            if (repository.count() != 0) return;
            repository.saveAll(List.of(
                trabajador("T-00123", "ID-001", "Ana María Pérez", "Andes Servicios", "Operaciones", "2019-03-15", "Administración"),
                trabajador("T-00456", "ID-002", "Luis Gómez", "Andes Industrial", "Administración", "2021-07-01", null),
                trabajador("T-00789", "ID-003", "María López", "Andes Comercial", "Ventas", "2018-01-10", "Operaciones"),
                trabajador("T-00004", "ID-004", "Carlos Mendoza", "Andes Logística", "Distribución", "2020-05-20", "Bodega"),
                trabajador("T-00005", "ID-005", "Sofía Torres", "Andes Servicios", "Tecnología", "2022-02-14", "Administración"),
                trabajador("T-00006", "ID-006", "Diego Ramírez", "Andes Industrial", "Producción", "2015-08-03", "Operaciones"),
                trabajador("T-00007", "ID-007", "Valentina Castro", "Andes Comercial", "Contabilidad", "2023-11-06", "Finanzas"),
                trabajador("T-00008", "ID-008", "Andrés Molina", "Andes Logística", "Bodega", "2017-06-12", "Distribución"),
                trabajador("T-00009", "ID-009", "Camila Herrera", "Andes Servicios", "Recursos Humanos", "2020-09-21", "Administración"),
                trabajador("T-00010", "ID-010", "José Pérez", "Andes Industrial", "Mantenimiento", "2016-04-18", "Operaciones"),
                trabajador("T-00011", "ID-011", "Lucía Vargas", "Andes Comercial", "Ventas", null, "Comercial"),
                trabajador("T-00012", "ID-012", "Mateo Ortiz", null, "Distribución", "2024-01-08", "Bodega")
            ));
        };
    }

    private Trabajador trabajador(String id, String identificacion, String nombre,
            String empresa, String area, String ingreso, String procedencia) {
        return new Trabajador(id, identificacion, nombre, empresa, area,
                ingreso == null ? null : LocalDate.parse(ingreso), procedencia);
    }
}
