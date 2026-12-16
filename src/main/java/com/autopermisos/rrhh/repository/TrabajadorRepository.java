package com.autopermisos.rrhh.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.autopermisos.rrhh.domain.Trabajador;

public interface TrabajadorRepository extends JpaRepository<Trabajador, Long> {

    Optional<Trabajador> findByTrabajadorIdExterno(String trabajadorIdExterno);

    @Query("""
            select t from Trabajador t
            where lower(t.nombreCompleto) like lower(concat('%', :q, '%'))
               or lower(t.identificacion) like lower(concat('%', :q, '%'))
               or lower(t.trabajadorIdExterno) like lower(concat('%', :q, '%'))
            order by t.nombreCompleto asc
            """)
    List<Trabajador> buscar(@Param("q") String q);
}
