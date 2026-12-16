package com.autopermisos.rrhh.trabajadores;

import java.time.LocalDate;
import jakarta.persistence.*;

/** Datos de lectura procedentes de la fuente corporativa. */
@Entity
@Table(name = "trabajadores")
public class Trabajador {
    @Id
    @Column(length = 50)
    private String id;
    @Column(nullable = false, unique = true, length = 30)
    private String identificacion;
    @Column(nullable = false, length = 150)
    private String nombre;
    @Column(length = 100)
    private String empresa;
    @Column(length = 100)
    private String area;
    private LocalDate fechaIngreso;
    @Column(name = "area_procedencia", length = 100)
    private String areaProcedencia;

    protected Trabajador() { }

    public Trabajador(String id, String identificacion, String nombre, String empresa,
            String area, LocalDate fechaIngreso, String areaProcedencia) {
        this.id = id;
        this.identificacion = identificacion;
        this.nombre = nombre;
        this.empresa = empresa;
        this.area = area;
        this.fechaIngreso = fechaIngreso;
        this.areaProcedencia = areaProcedencia;
    }

    public String getId() { return id; }
    public String getIdentificacion() { return identificacion; }
    public String getNombre() { return nombre; }
    public String getEmpresa() { return empresa; }
    public String getArea() { return area; }
    public LocalDate getFechaIngreso() { return fechaIngreso; }
    public String getAreaProcedencia() { return areaProcedencia; }
}
