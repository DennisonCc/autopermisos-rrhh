package com.autopermisos.rrhh.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "permiso_formatos")
public class PermisoFormato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "permiso_id", nullable = false)
    private Permiso permiso;

    @Column(name = "formato_codigo", nullable = false, length = 20)
    private String formatoCodigo;

    @Column(name = "formato_nombre", nullable = false, length = 150)
    private String formatoNombre;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    @Column(name = "plantilla_version", nullable = false)
    private Integer plantillaVersion = 1;

    @Column(name = "nombre_trabajador", nullable = false, length = 150)
    private String nombreTrabajador;

    @Column(name = "area_actual", nullable = false, length = 120)
    private String areaActual;

    @Column(name = "fecha_emision_texto", length = 30)
    private String fechaEmisionTexto;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Permiso getPermiso() {
        return permiso;
    }

    public void setPermiso(Permiso permiso) {
        this.permiso = permiso;
    }

    public String getFormatoCodigo() {
        return formatoCodigo;
    }

    public void setFormatoCodigo(String formatoCodigo) {
        this.formatoCodigo = formatoCodigo;
    }

    public String getFormatoNombre() {
        return formatoNombre;
    }

    public void setFormatoNombre(String formatoNombre) {
        this.formatoNombre = formatoNombre;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public Integer getPlantillaVersion() {
        return plantillaVersion;
    }

    public void setPlantillaVersion(Integer plantillaVersion) {
        this.plantillaVersion = plantillaVersion;
    }

    public String getNombreTrabajador() {
        return nombreTrabajador;
    }

    public void setNombreTrabajador(String nombreTrabajador) {
        this.nombreTrabajador = nombreTrabajador;
    }

    public String getAreaActual() {
        return areaActual;
    }

    public void setAreaActual(String areaActual) {
        this.areaActual = areaActual;
    }

    public String getFechaEmisionTexto() {
        return fechaEmisionTexto;
    }

    public void setFechaEmisionTexto(String fechaEmisionTexto) {
        this.fechaEmisionTexto = fechaEmisionTexto;
    }
}
