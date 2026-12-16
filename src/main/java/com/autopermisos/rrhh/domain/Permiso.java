package com.autopermisos.rrhh.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "permisos")
public class Permiso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trabajador_id_externo", nullable = false, length = 50)
    private String trabajadorIdExterno;

    @Column(name = "nombre_trabajador", nullable = false, length = 150)
    private String nombreTrabajador;

    @Column(name = "empresa_actual_codigo", nullable = false, length = 20)
    private String empresaActualCodigo;

    @Column(name = "area_actual_codigo", nullable = false, length = 20)
    private String areaActualCodigo;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;

    @Column(name = "area_procedencia_codigo", length = 20)
    private String areaProcedenciaCodigo;

    @Column(name = "identificacion", length = 30)
    private String identificacion;

    @Column(name = "empresa_actual_nombre", length = 120)
    private String empresaActualNombre;

    @Column(name = "area_actual_nombre", length = 120)
    private String areaActualNombre;

    @Column(name = "area_procedencia_nombre", length = 120)
    private String areaProcedenciaNombre;

    @Column(name = "antiguedad_meses")
    private Integer antiguedadMeses;

    @Column(name = "regla_codigo", length = 30)
    private String reglaCodigo;

    @Column(name = "regla_version")
    private Integer reglaVersion;

    @Column(name = "usuario_creador", length = 80)
    private String usuarioCreador;

    @Column(name = "usuario_emisor", length = 80)
    private String usuarioEmisor;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoPermiso estado = EstadoPermiso.BORRADOR;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @Column(name = "fecha_hora_emision")
    private Instant fechaHoraEmision;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    @OneToMany(mappedBy = "permiso", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("orden ASC")
    private List<PermisoFormato> formatos = new ArrayList<>();

    @PrePersist
    void prePersist() {
        if (fechaCreacion == null) {
            fechaCreacion = Instant.now();
        }
        if (estado == null) {
            estado = EstadoPermiso.BORRADOR;
        }
    }

    public boolean esEditable() {
        return estado == EstadoPermiso.BORRADOR;
    }

    public boolean esCancelable() {
        return estado == EstadoPermiso.BORRADOR || estado == EstadoPermiso.EN_REVISION;
    }

    public boolean esConfirmable() {
        return estado == EstadoPermiso.EN_REVISION;
    }

    public void agregarFormato(PermisoFormato formato) {
        formato.setPermiso(this);
        formatos.add(formato);
    }

    public void limpiarFormatos() {
        formatos.clear();
    }

    public List<PermisoFormato> getFormatosOrdenados() {
        return formatos.stream()
                .sorted(Comparator.comparing(PermisoFormato::getOrden))
                .toList();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTrabajadorIdExterno() {
        return trabajadorIdExterno;
    }

    public void setTrabajadorIdExterno(String trabajadorIdExterno) {
        this.trabajadorIdExterno = trabajadorIdExterno;
    }

    public String getNombreTrabajador() {
        return nombreTrabajador;
    }

    public void setNombreTrabajador(String nombreTrabajador) {
        this.nombreTrabajador = nombreTrabajador;
    }

    public String getEmpresaActualCodigo() {
        return empresaActualCodigo;
    }

    public void setEmpresaActualCodigo(String empresaActualCodigo) {
        this.empresaActualCodigo = empresaActualCodigo;
    }

    public String getAreaActualCodigo() {
        return areaActualCodigo;
    }

    public void setAreaActualCodigo(String areaActualCodigo) {
        this.areaActualCodigo = areaActualCodigo;
    }

    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public String getAreaProcedenciaCodigo() {
        return areaProcedenciaCodigo;
    }

    public void setAreaProcedenciaCodigo(String areaProcedenciaCodigo) {
        this.areaProcedenciaCodigo = areaProcedenciaCodigo;
    }

    public EstadoPermiso getEstado() {
        return estado;
    }

    public void setEstado(EstadoPermiso estado) {
        this.estado = estado;
    }

    public Instant getFechaCreacion() {
        return fechaCreacion;
    }

    public Instant getFechaHoraEmision() {
        return fechaHoraEmision;
    }

    public void setFechaHoraEmision(Instant fechaHoraEmision) {
        this.fechaHoraEmision = fechaHoraEmision;
    }

    public Long getVersion() {
        return version;
    }

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public String getEmpresaActualNombre() {
        return empresaActualNombre;
    }

    public void setEmpresaActualNombre(String empresaActualNombre) {
        this.empresaActualNombre = empresaActualNombre;
    }

    public String getAreaActualNombre() {
        return areaActualNombre;
    }

    public void setAreaActualNombre(String areaActualNombre) {
        this.areaActualNombre = areaActualNombre;
    }

    public String getAreaProcedenciaNombre() {
        return areaProcedenciaNombre;
    }

    public void setAreaProcedenciaNombre(String areaProcedenciaNombre) {
        this.areaProcedenciaNombre = areaProcedenciaNombre;
    }

    public Integer getAntiguedadMeses() {
        return antiguedadMeses;
    }

    public void setAntiguedadMeses(Integer antiguedadMeses) {
        this.antiguedadMeses = antiguedadMeses;
    }

    public String getReglaCodigo() {
        return reglaCodigo;
    }

    public void setReglaCodigo(String reglaCodigo) {
        this.reglaCodigo = reglaCodigo;
    }

    public Integer getReglaVersion() {
        return reglaVersion;
    }

    public void setReglaVersion(Integer reglaVersion) {
        this.reglaVersion = reglaVersion;
    }

    public String getUsuarioCreador() {
        return usuarioCreador;
    }

    public void setUsuarioCreador(String usuarioCreador) {
        this.usuarioCreador = usuarioCreador;
    }

    public String getUsuarioEmisor() {
        return usuarioEmisor;
    }

    public void setUsuarioEmisor(String usuarioEmisor) {
        this.usuarioEmisor = usuarioEmisor;
    }

    public List<PermisoFormato> getFormatos() {
        return formatos;
    }
}

