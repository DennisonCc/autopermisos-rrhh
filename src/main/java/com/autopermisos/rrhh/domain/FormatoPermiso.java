package com.autopermisos.rrhh.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "formatos_permiso")
public class FormatoPermiso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", nullable = false, unique = true, length = 20)
    private String codigo;

    @Column(name = "nombre", nullable = false, length = 150)
    private String nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "plantilla_codigo", nullable = false, length = 50)
    private String plantillaCodigo;

    @Column(name = "version_plantilla", nullable = false)
    private Integer versionPlantilla = 1;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getPlantillaCodigo() {
        return plantillaCodigo;
    }

    public void setPlantillaCodigo(String plantillaCodigo) {
        this.plantillaCodigo = plantillaCodigo;
    }

    public Integer getVersionPlantilla() {
        return versionPlantilla;
    }

    public void setVersionPlantilla(Integer versionPlantilla) {
        this.versionPlantilla = versionPlantilla;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
