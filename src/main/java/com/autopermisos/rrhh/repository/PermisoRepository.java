package com.autopermisos.rrhh.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autopermisos.rrhh.domain.Permiso;

public interface PermisoRepository extends JpaRepository<Permiso, Long> {
}
