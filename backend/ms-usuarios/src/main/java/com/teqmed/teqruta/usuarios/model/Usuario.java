package com.teqmed.teqruta.usuarios.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, unique = true, length = 150)
    private String correo;

    @Column(nullable = false, length = 120)
    private String claveHash;

    @Column(nullable = false, length = 50)
    private String perfil; // Técnico, Jefe Técnico, Admin / Finanzas

    @Column(nullable = false)
    private boolean activo = true;

    public Usuario() {}

    public Usuario(String nombre, String correo, String claveHash, String perfil) {
        this.nombre = nombre;
        this.correo = correo.trim().toLowerCase();
        this.claveHash = claveHash;
        this.perfil = perfil;
        this.activo = true;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getClaveHash() { return claveHash; }
    public void setClaveHash(String claveHash) { this.claveHash = claveHash; }

    public String getPerfil() { return perfil; }
    public void setPerfil(String perfil) { this.perfil = perfil; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
