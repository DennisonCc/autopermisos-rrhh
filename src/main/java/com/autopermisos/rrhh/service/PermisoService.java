package com.autopermisos.rrhh.service;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.domain.Permiso;
import com.autopermisos.rrhh.dto.PermisoRequest;
import com.autopermisos.rrhh.dto.PermisoResponse;
import com.autopermisos.rrhh.exception.RecursoNoEncontradoException;
import com.autopermisos.rrhh.exception.ReglaNegocioException;
import com.autopermisos.rrhh.repository.PermisoRepository;

@Service
public class PermisoService {

    private final PermisoRepository permisoRepository;

    public PermisoService(PermisoRepository permisoRepository) {
        this.permisoRepository = permisoRepository;
    }

    @Transactional(readOnly = true)
    public List<PermisoResponse> listar(EstadoPermiso estado) {
        Sort orden = Sort.by(Sort.Direction.ASC, "id");
        List<Permiso> permisos = estado == null
                ? permisoRepository.findAll(orden)
                : permisoRepository.findByEstado(estado, orden);
        return permisos.stream()
                .map(PermisoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public PermisoResponse obtener(Long id) {
        return PermisoResponse.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public long contarBorradores() {
        return permisoRepository.countByEstado(EstadoPermiso.BORRADOR);
    }

    @Transactional
    public PermisoResponse crear(PermisoRequest solicitud) {
        Permiso permiso = new Permiso();
        aplicarDatos(permiso, solicitud);
        return PermisoResponse.desde(permisoRepository.saveAndFlush(permiso));
    }

    @Transactional
    public PermisoResponse actualizar(Long id, PermisoRequest solicitud) {
        Permiso permiso = buscar(id);

        if (!permiso.esEditable()) {
            throw new ReglaNegocioException(
                    "Solo se puede modificar un permiso en estado BORRADOR; estado actual: "
                            + permiso.getEstado());
        }

        aplicarDatos(permiso, solicitud);
        return PermisoResponse.desde(permisoRepository.saveAndFlush(permiso));
    }

    @Transactional
    public PermisoResponse cancelar(Long id) {
        Permiso permiso = buscar(id);

        if (!permiso.esCancelable()) {
            throw new ReglaNegocioException(
                    "No se puede cancelar un permiso en estado " + permiso.getEstado());
        }

        permiso.setEstado(EstadoPermiso.CANCELADO);
        return PermisoResponse.desde(permisoRepository.saveAndFlush(permiso));
    }

    private Permiso buscar(Long id) {
        return permisoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "No se encontró el permiso con id " + id));
    }

    private void aplicarDatos(Permiso permiso, PermisoRequest solicitud) {
        permiso.setTrabajadorIdExterno(limpiar(solicitud.trabajadorIdExterno()));
        permiso.setNombreTrabajador(limpiar(solicitud.nombreTrabajador()));
        permiso.setEmpresaActualCodigo(limpiar(solicitud.empresaActualCodigo()));
        permiso.setAreaActualCodigo(limpiar(solicitud.areaActualCodigo()));
        permiso.setFechaIngreso(solicitud.fechaIngreso());
        permiso.setAreaProcedenciaCodigo(
                StringUtils.hasText(solicitud.areaProcedenciaCodigo())
                        ? solicitud.areaProcedenciaCodigo().trim()
                        : null);
    }

    private String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
