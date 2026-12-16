package com.autopermisos.rrhh.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.autopermisos.rrhh.domain.EstadoPermiso;
import com.autopermisos.rrhh.domain.Permiso;
import com.autopermisos.rrhh.domain.PermisoFormato;
import com.autopermisos.rrhh.domain.ReglaAsignacion;
import com.autopermisos.rrhh.domain.ReglaFormato;
import com.autopermisos.rrhh.domain.Trabajador;
import com.autopermisos.rrhh.dto.PermisoRequest;
import com.autopermisos.rrhh.dto.PermisoResponse;
import com.autopermisos.rrhh.exception.RecursoNoEncontradoException;
import com.autopermisos.rrhh.exception.ReglaNegocioException;
import com.autopermisos.rrhh.repository.PermisoRepository;

@Service
public class PermisoService {

    private static final ZoneId ZONA_ECUADOR = ZoneId.of("America/Guayaquil");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final PermisoRepository permisoRepository;
    private final TrabajadorService trabajadorService;
    private final ReglaService reglaService;

    public PermisoService(PermisoRepository permisoRepository,
                          TrabajadorService trabajadorService,
                          ReglaService reglaService) {
        this.permisoRepository = permisoRepository;
        this.trabajadorService = trabajadorService;
        this.reglaService = reglaService;
    }

    @Transactional(readOnly = true)
    public List<PermisoResponse> listar() {
        return permisoRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(PermisoResponse::desde)
                .toList();
    }

    @Transactional(readOnly = true)
    public PermisoResponse obtener(Long id) {
        return PermisoResponse.desde(buscar(id));
    }

    @Transactional(readOnly = true)
    public Permiso obtenerEntidad(Long id) {
        return buscar(id);
    }

    @Transactional
    public PermisoResponse crear(PermisoRequest solicitud) {
        Permiso permiso = new Permiso();
        aplicarDatos(permiso, solicitud);
        return PermisoResponse.desde(permisoRepository.save(permiso));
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
        return PermisoResponse.desde(permisoRepository.save(permiso));
    }

    @Transactional
    public PermisoResponse cancelar(Long id) {
        Permiso permiso = buscar(id);

        if (!permiso.esCancelable()) {
            throw new ReglaNegocioException(
                    "No se puede cancelar un permiso en estado " + permiso.getEstado());
        }

        permiso.setEstado(EstadoPermiso.CANCELADO);
        return PermisoResponse.desde(permisoRepository.save(permiso));
    }

    @Transactional
    public Permiso prepararDesdeTrabajador(String trabajadorIdExterno, String usuarioCreador) {
        Trabajador trabajador = trabajadorService.obtenerPorIdExterno(trabajadorIdExterno);
        LocalDate fechaReferencia = LocalDate.now(ZONA_ECUADOR);
        ReglaAsignacion regla = reglaService.resolverPara(trabajador, fechaReferencia);

        Permiso permiso = new Permiso();
        permiso.setTrabajadorIdExterno(trabajador.getTrabajadorIdExterno());
        permiso.setIdentificacion(trabajador.getIdentificacion());
        permiso.setNombreTrabajador(trabajador.getNombreCompleto());
        permiso.setEmpresaActualCodigo(trabajador.getEmpresaActualCodigo());
        permiso.setEmpresaActualNombre(trabajador.getEmpresaActualNombre());
        permiso.setAreaActualCodigo(trabajador.getAreaActualCodigo());
        permiso.setAreaActualNombre(trabajador.getAreaActualNombre());
        permiso.setFechaIngreso(trabajador.getFechaIngreso());
        permiso.setAreaProcedenciaCodigo(trabajador.getAreaProcedenciaCodigo());
        permiso.setAreaProcedenciaNombre(trabajador.getAreaProcedenciaNombre());
        permiso.setAntiguedadMeses(trabajador.calcularAntiguedadMeses(fechaReferencia));
        permiso.setReglaCodigo(regla.getCodigo());
        permiso.setReglaVersion(regla.getVersionRegla());
        permiso.setUsuarioCreador(usuarioCreador);
        permiso.setEstado(EstadoPermiso.EN_REVISION);

        String fechaEmisionTexto = fechaReferencia.format(FORMATO_FECHA);
        permiso.limpiarFormatos();
        for (ReglaFormato reglaFormato : regla.getFormatosOrdenados()) {
            PermisoFormato formato = new PermisoFormato();
            formato.setFormatoCodigo(reglaFormato.getFormato().getCodigo());
            formato.setFormatoNombre(reglaFormato.getFormato().getNombre());
            formato.setOrden(reglaFormato.getOrden());
            formato.setPlantillaVersion(reglaFormato.getFormato().getVersionPlantilla());
            formato.setNombreTrabajador(trabajador.getNombreCompleto());
            formato.setAreaActual(trabajador.getAreaActualNombre());
            formato.setFechaEmisionTexto(fechaEmisionTexto);
            permiso.agregarFormato(formato);
        }

        return permisoRepository.save(permiso);
    }

    @Transactional
    public Permiso confirmar(Long id, String usuarioEmisor) {
        Permiso permiso = buscar(id);
        if (permiso.getEstado() == EstadoPermiso.EMITIDO) {
            return permiso;
        }
        if (!permiso.esConfirmable()) {
            throw new ReglaNegocioException(
                    "Solo se puede confirmar un permiso en estado EN_REVISION; estado actual: "
                            + permiso.getEstado());
        }
        permiso.setEstado(EstadoPermiso.EMITIDO);
        permiso.setUsuarioEmisor(usuarioEmisor);
        permiso.setFechaHoraEmision(Instant.now());
        String fechaEmisionTexto = LocalDate.now(ZONA_ECUADOR).format(FORMATO_FECHA);
        for (PermisoFormato formato : permiso.getFormatos()) {
            formato.setFechaEmisionTexto(fechaEmisionTexto);
        }
        return permisoRepository.save(permiso);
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
