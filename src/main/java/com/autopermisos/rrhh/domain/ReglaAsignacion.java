package com.autopermisos.rrhh.domain;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

@Entity
@Table(name = "reglas_asignacion")
public class ReglaAsignacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo", nullable = false, length = 30)
    private String codigo;

    @Column(name = "version_regla", nullable = false)
    private Integer versionRegla = 1;

    @Column(name = "empresa_actual_codigo", nullable = false, length = 20)
    private String empresaActualCodigo;

    @Column(name = "area_procedencia_codigo", nullable = false, length = 20)
    private String areaProcedenciaCodigo;

    @Column(name = "antiguedad_min_meses", nullable = false)
    private Integer antiguedadMinMeses = 0;

    @Column(name = "antiguedad_max_meses")
    private Integer antiguedadMaxMeses;

    @Column(name = "vigente_desde", nullable = false)
    private LocalDate vigenteDesde;

    @Column(name = "vigente_hasta")
    private LocalDate vigenteHasta;

    @Column(name = "prioridad", nullable = false)
    private Integer prioridad = 100;

    @Column(name = "activa", nullable = false)
    private boolean activa = true;

    @OneToMany(mappedBy = "regla", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("orden ASC")
    private List<ReglaFormato> formatos = new ArrayList<>();

    public boolean aplicaA(String empresaCodigo, String areaProcedencia, int antiguedadMeses, LocalDate fecha) {
        if (!activa) {
            return false;
        }
        if (!empresaActualCodigo.equalsIgnoreCase(empresaCodigo)) {
            return false;
        }
        if (!areaProcedenciaCodigo.equalsIgnoreCase(areaProcedencia)) {
            return false;
        }
        if (antiguedadMeses < antiguedadMinMeses) {
            return false;
        }
        if (antiguedadMaxMeses != null && antiguedadMeses > antiguedadMaxMeses) {
            return false;
        }
        if (fecha.isBefore(vigenteDesde)) {
            return false;
        }
        if (vigenteHasta != null && fecha.isAfter(vigenteHasta)) {
            return false;
        }
        return true;
    }

    public List<ReglaFormato> getFormatosOrdenados() {
        return formatos.stream()
                .sorted(Comparator.comparing(ReglaFormato::getOrden))
                .toList();
    }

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

    public Integer getVersionRegla() {
        return versionRegla;
    }

    public void setVersionRegla(Integer versionRegla) {
        this.versionRegla = versionRegla;
    }

    public String getEmpresaActualCodigo() {
        return empresaActualCodigo;
    }

    public void setEmpresaActualCodigo(String empresaActualCodigo) {
        this.empresaActualCodigo = empresaActualCodigo;
    }

    public String getAreaProcedenciaCodigo() {
        return areaProcedenciaCodigo;
    }

    public void setAreaProcedenciaCodigo(String areaProcedenciaCodigo) {
        this.areaProcedenciaCodigo = areaProcedenciaCodigo;
    }

    public Integer getAntiguedadMinMeses() {
        return antiguedadMinMeses;
    }

    public void setAntiguedadMinMeses(Integer antiguedadMinMeses) {
        this.antiguedadMinMeses = antiguedadMinMeses;
    }

    public Integer getAntiguedadMaxMeses() {
        return antiguedadMaxMeses;
    }

    public void setAntiguedadMaxMeses(Integer antiguedadMaxMeses) {
        this.antiguedadMaxMeses = antiguedadMaxMeses;
    }

    public LocalDate getVigenteDesde() {
        return vigenteDesde;
    }

    public void setVigenteDesde(LocalDate vigenteDesde) {
        this.vigenteDesde = vigenteDesde;
    }

    public LocalDate getVigenteHasta() {
        return vigenteHasta;
    }

    public void setVigenteHasta(LocalDate vigenteHasta) {
        this.vigenteHasta = vigenteHasta;
    }

    public Integer getPrioridad() {
        return prioridad;
    }

    public void setPrioridad(Integer prioridad) {
        this.prioridad = prioridad;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }

    public List<ReglaFormato> getFormatos() {
        return formatos;
    }

    public void setFormatos(List<ReglaFormato> formatos) {
        this.formatos = formatos;
    }
}
