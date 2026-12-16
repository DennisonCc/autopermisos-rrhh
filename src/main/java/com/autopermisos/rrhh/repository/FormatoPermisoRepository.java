package com.autopermisos.rrhh.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autopermisos.rrhh.domain.FormatoPermiso;

public interface FormatoPermisoRepository extends JpaRepository<FormatoPermiso, Long> {
    Optional<FormatoPermiso> findByCodigo(String codigo);
}
