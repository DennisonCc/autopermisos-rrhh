package com.autopermisos.rrhh.trabajadores;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TrabajadorRepository extends JpaRepository<Trabajador, String> {
    @Query("select count(distinct t.empresa) from Trabajador t where t.empresa is not null and trim(t.empresa) <> ''")
    long contarEmpresas();

    @Query("""
            select count(t) from Trabajador t where
              t.empresa is null or trim(t.empresa) = '' or t.area is null or trim(t.area) = ''
              or t.areaProcedencia is null or trim(t.areaProcedencia) = ''
              or t.fechaIngreso is null or t.fechaIngreso > :fecha
            """)
    long contarIncompletos(@Param("fecha") java.time.LocalDate fecha);

    @Query("""
            select t from Trabajador t
            where lower(t.nombre) like lower(concat('%', :criterio, '%')) escape '!'
               or lower(t.identificacion) like lower(concat('%', :criterio, '%')) escape '!'
               or lower(t.id) like lower(concat('%', :criterio, '%')) escape '!'
            order by t.nombre, t.id
            """)
    List<Trabajador> buscar(@Param("criterio") String criterio, Pageable limite);
}
