package com.autopermisos.rrhh.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.autopermisos.rrhh.domain.ReglaAsignacion;

public interface ReglaAsignacionRepository extends JpaRepository<ReglaAsignacion, Long> {
    List<ReglaAsignacion> findByActivaTrue();
}
