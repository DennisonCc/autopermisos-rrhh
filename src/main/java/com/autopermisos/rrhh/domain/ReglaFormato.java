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
@Table(name = "regla_formatos")
public class ReglaFormato {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "regla_id", nullable = false)
    private ReglaAsignacion regla;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "formato_id", nullable = false)
    private FormatoPermiso formato;

    @Column(name = "orden", nullable = false)
    private Integer orden;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ReglaAsignacion getRegla() {
        return regla;
    }

    public void setRegla(ReglaAsignacion regla) {
        this.regla = regla;
    }

    public FormatoPermiso getFormato() {
        return formato;
    }

    public void setFormato(FormatoPermiso formato) {
        this.formato = formato;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }
}
