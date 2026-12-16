package com.autopermisos.rrhh.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;

import com.autopermisos.rrhh.domain.FormatoPermiso;
import com.autopermisos.rrhh.domain.ReglaAsignacion;
import com.autopermisos.rrhh.domain.ReglaFormato;
import com.autopermisos.rrhh.domain.Trabajador;
import com.autopermisos.rrhh.repository.FormatoPermisoRepository;
import com.autopermisos.rrhh.repository.ReglaAsignacionRepository;
import com.autopermisos.rrhh.repository.TrabajadorRepository;

@Configuration
@Profile("dev")
public class DevCatalogInitializer {

    @Bean
    @Order(1)
    CommandLineRunner cargarCatalogoDemo(
            TrabajadorRepository trabajadorRepository,
            FormatoPermisoRepository formatoPermisoRepository,
            ReglaAsignacionRepository reglaAsignacionRepository) {

        return args -> {
            if (trabajadorRepository.count() == 0) {
                trabajadorRepository.saveAll(List.of(
                        crearTrabajador("T-00123", "0102030405", "Ana María Pérez",
                                "EMP-02", "Empresa Dos", "AREA-OPE", "Operaciones",
                                LocalDate.of(2019, 3, 15), "AREA-ADM", "Administración"),
                        crearTrabajador("T-00456", "1723456789", "Luis Gómez",
                                "EMP-01", "Empresa Uno", "AREA-ADM", "Administración",
                                LocalDate.of(2021, 7, 1), null, null),
                        crearTrabajador("T-00789", "0923456781", "María López",
                                "EMP-03", "Empresa Tres", "AREA-VEN", "Ventas",
                                LocalDate.of(2018, 1, 10), "AREA-OPE", "Operaciones"),
                        crearTrabajador("T-00010", "1102233445", "Carlos Jiménez",
                                "EMP-01", "Empresa Uno", "AREA-FIN", "Finanzas",
                                LocalDate.of(2015, 5, 20), "AREA-ADM", "Administración")));
            }

            if (formatoPermisoRepository.count() == 0) {
                FormatoPermiso f1 = crearFormato("F-01", "Solicitud de permiso personal", "Formato base de solicitud.", "TPL-01");
                FormatoPermiso f2 = crearFormato("F-02", "Autorización de jefe inmediato", "Formato de autorización.", "TPL-02");
                FormatoPermiso f3 = crearFormato("F-03", "Registro de RRHH", "Formato de registro interno de RRHH.", "TPL-03");
                formatoPermisoRepository.saveAll(List.of(f1, f2, f3));

                ReglaAsignacion r1 = crearRegla("R-001", 1, "EMP-02", "AREA-ADM", 0, 120, 100);
                r1.getFormatos().add(crearReglaFormato(r1, f1, 1));
                r1.getFormatos().add(crearReglaFormato(r1, f2, 2));
                r1.getFormatos().add(crearReglaFormato(r1, f3, 3));
                reglaAsignacionRepository.save(r1);

                ReglaAsignacion r2 = crearRegla("R-002", 1, "EMP-01", "AREA-ADM", 0, null, 100);
                r2.getFormatos().add(crearReglaFormato(r2, f1, 1));
                r2.getFormatos().add(crearReglaFormato(r2, f2, 2));
                r2.getFormatos().add(crearReglaFormato(r2, f3, 3));
                reglaAsignacionRepository.save(r2);

                ReglaAsignacion r3 = crearRegla("R-003", 1, "EMP-03", "AREA-OPE", 0, null, 100);
                r3.getFormatos().add(crearReglaFormato(r3, f1, 1));
                r3.getFormatos().add(crearReglaFormato(r3, f2, 2));
                r3.getFormatos().add(crearReglaFormato(r3, f3, 3));
                reglaAsignacionRepository.save(r3);
            }
        };
    }

    private Trabajador crearTrabajador(String idExterno, String identificacion, String nombre,
                                       String empresaCodigo, String empresaNombre,
                                       String areaCodigo, String areaNombre,
                                       LocalDate fechaIngreso,
                                       String areaProcCodigo, String areaProcNombre) {
        Trabajador t = new Trabajador();
        t.setTrabajadorIdExterno(idExterno);
        t.setIdentificacion(identificacion);
        t.setNombreCompleto(nombre);
        t.setEmpresaActualCodigo(empresaCodigo);
        t.setEmpresaActualNombre(empresaNombre);
        t.setAreaActualCodigo(areaCodigo);
        t.setAreaActualNombre(areaNombre);
        t.setFechaIngreso(fechaIngreso);
        t.setAreaProcedenciaCodigo(areaProcCodigo);
        t.setAreaProcedenciaNombre(areaProcNombre);
        return t;
    }

    private FormatoPermiso crearFormato(String codigo, String nombre, String descripcion, String plantilla) {
        FormatoPermiso f = new FormatoPermiso();
        f.setCodigo(codigo);
        f.setNombre(nombre);
        f.setDescripcion(descripcion);
        f.setPlantillaCodigo(plantilla);
        f.setVersionPlantilla(1);
        f.setActivo(true);
        return f;
    }

    private ReglaAsignacion crearRegla(String codigo, int version, String empresa, String areaProc,
                                       int minMeses, Integer maxMeses, int prioridad) {
        ReglaAsignacion r = new ReglaAsignacion();
        r.setCodigo(codigo);
        r.setVersionRegla(version);
        r.setEmpresaActualCodigo(empresa);
        r.setAreaProcedenciaCodigo(areaProc);
        r.setAntiguedadMinMeses(minMeses);
        r.setAntiguedadMaxMeses(maxMeses);
        r.setVigenteDesde(LocalDate.of(2020, 1, 1));
        r.setPrioridad(prioridad);
        r.setActiva(true);
        return r;
    }

    private ReglaFormato crearReglaFormato(ReglaAsignacion regla, FormatoPermiso formato, int orden) {
        ReglaFormato rf = new ReglaFormato();
        rf.setRegla(regla);
        rf.setFormato(formato);
        rf.setOrden(orden);
        return rf;
    }
}
