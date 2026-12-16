package com.autopermisos.rrhh.repository;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.domain.Permiso;

public interface PermisoRepository extends JpaRepository<Permiso, Long> {
    List<Permiso> findByEstado(EstadoPermiso estado, Sort orden);
    long countByEstado(EstadoPermiso estado);
}
