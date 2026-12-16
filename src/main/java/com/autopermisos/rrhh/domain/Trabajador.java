package com.autopermisos.rrhh.domain;

import java.time.LocalDate;
import java.time.Period;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "trabajadores")
public class Trabajador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "trabajador_id_externo", nullable = false, unique = true, length = 50)
    private String trabajadorIdExterno;

    @Column(name = "identificacion", nullable = false, length = 20)
    private String identificacion;

    @Column(name = "nombre_completo", nullable = false, length = 150)
    private String nombreCompleto;

    @Column(name = "empresa_actual_codigo", nullable = false, length = 20)
    private String empresaActualCodigo;

    @Column(name = "empresa_actual_nombre", nullable = false, length = 120)
    private String empresaActualNombre;

    @Column(name = "area_actual_codigo", nullable = false, length = 20)
    private String areaActualCodigo;

    @Column(name = "area_actual_nombre", nullable = false, length = 120)
    private String areaActualNombre;

    @Column(name = "fecha_ingreso", nullable = false)
    private LocalDate fechaIngreso;

    @Column(name = "area_procedencia_codigo", length = 20)
    private String areaProcedenciaCodigo;

    @Column(name = "area_procedencia_nombre", length = 120)
    private String areaProcedenciaNombre;

    public int calcularAntiguedadMeses(LocalDate fechaReferencia) {
        if (fechaIngreso == null || fechaReferencia == null || fechaReferencia.isBefore(fechaIngreso)) {
            return 0;
        }
        Period periodo = Period.between(fechaIngreso, fechaReferencia);
        return (periodo.getYears() * 12) + periodo.getMonths();
    }

    public boolean tieneAreaProcedencia() {
        return areaProcedenciaCodigo != null && !areaProcedenciaCodigo.isBlank();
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

    public String getIdentificacion() {
        return identificacion;
    }

    public void setIdentificacion(String identificacion) {
        this.identificacion = identificacion;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getEmpresaActualCodigo() {
        return empresaActualCodigo;
    }

    public void setEmpresaActualCodigo(String empresaActualCodigo) {
        this.empresaActualCodigo = empresaActualCodigo;
    }

    public String getEmpresaActualNombre() {
        return empresaActualNombre;
    }

    public void setEmpresaActualNombre(String empresaActualNombre) {
        this.empresaActualNombre = empresaActualNombre;
    }

    public String getAreaActualCodigo() {
        return areaActualCodigo;
    }

    public void setAreaActualCodigo(String areaActualCodigo) {
        this.areaActualCodigo = areaActualCodigo;
    }

    public String getAreaActualNombre() {
        return areaActualNombre;
    }

    public void setAreaActualNombre(String areaActualNombre) {
        this.areaActualNombre = areaActualNombre;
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

    public String getAreaProcedenciaNombre() {
        return areaProcedenciaNombre;
    }

    public void setAreaProcedenciaNombre(String areaProcedenciaNombre) {
        this.areaProcedenciaNombre = areaProcedenciaNombre;
    }
}
