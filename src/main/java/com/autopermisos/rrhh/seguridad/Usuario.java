package com.autopermisos.rrhh.seguridad;

import jakarta.persistence.*;

@Entity
@Table(name="usuarios")
public class Usuario {
    @Id @Column(length=80)
    private String username;
    @Column(nullable=false, length=100)
    private String passwordHash;
    @Column(nullable=false, length=40)
    private String rol;

    protected Usuario() { }
    public Usuario(String username, String passwordHash, String rol) {
        this.username=username; this.passwordHash=passwordHash; this.rol=rol;
    }
    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRol() { return rol; }
}
