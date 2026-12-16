package com.autopermisos.rrhh.config;

import java.time.LocalDate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.domain.Permiso;
import com.autopermisos.rrhh.repository.PermisoRepository;

@Configuration
@Profile({"dev", "local"})
public class DevDataInitializer {

    @Bean
    CommandLineRunner cargarDatosDeEjemplo(PermisoRepository permisoRepository) {
        return args -> {
            if (permisoRepository.count() > 0) {
                return;
            }

            permisoRepository.save(crearPermiso(
                    "T-00123",
                    "Ana María Pérez",
                    "EMP-02",
                    "AREA-OPE",
                    LocalDate.of(2019, 3, 15),
                    "AREA-ADM",
                    EstadoPermiso.BORRADOR));

            permisoRepository.save(crearPermiso(
                    "T-00456",
                    "Luis Gómez",
                    "EMP-01",
                    "AREA-ADM",
                    LocalDate.of(2021, 7, 1),
                    null,
                    EstadoPermiso.CANCELADO));

            permisoRepository.save(crearPermiso(
                    "T-00789",
                    "María López",
                    "EMP-03",
                    "AREA-VEN",
                    LocalDate.of(2018, 1, 10),
                    "AREA-OPE",
                    EstadoPermiso.BORRADOR));
        };
    }

    private Permiso crearPermiso(
            String trabajadorIdExterno,
            String nombreTrabajador,
            String empresaActualCodigo,
            String areaActualCodigo,
            LocalDate fechaIngreso,
            String areaProcedenciaCodigo,
            EstadoPermiso estado) {

        Permiso permiso = new Permiso();
        permiso.setTrabajadorIdExterno(trabajadorIdExterno);
        permiso.setNombreTrabajador(nombreTrabajador);
        permiso.setEmpresaActualCodigo(empresaActualCodigo);
        permiso.setAreaActualCodigo(areaActualCodigo);
        permiso.setFechaIngreso(fechaIngreso);
        permiso.setAreaProcedenciaCodigo(areaProcedenciaCodigo);
        permiso.setEstado(estado);
        return permiso;
    }
}
