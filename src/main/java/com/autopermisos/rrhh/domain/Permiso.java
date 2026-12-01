package com.autopermisos.rrhh.domain;

import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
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
}
