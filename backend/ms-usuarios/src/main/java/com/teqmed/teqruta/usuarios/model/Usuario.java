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
    private String perfil; // 4 roles: Técnico, Jefe Técnico, Finanzas, Administrador

    @Column(length = 30)
    private String telefono = "";

    @Column(length = 120)
    private String cargo = "";

    @Column(length = 500)
    private String fotoPerfil = "";

    @Column(length = 16)
    private String codigoRecuperacion;

    @Column(nullable = false)
    private boolean activo = true;

    public Usuario() {}

    public Usuario(String nombre, String correo, String claveHash, String perfil) {
        this(nombre, correo, claveHash, perfil, "", "");
    }

    public Usuario(String nombre, String correo, String claveHash, String perfil, String telefono, String cargo) {
        this.nombre = nombre;
        this.correo = correo.trim().toLowerCase();
        this.claveHash = claveHash;
        this.perfil = perfil;
        this.telefono = telefono != null ? telefono.trim() : "";
        this.cargo = cargo != null ? cargo.trim() : "";
        this.fotoPerfil = "";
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

    public String getTelefono() { return telefono != null ? telefono : ""; }
    public void setTelefono(String telefono) { this.telefono = telefono != null ? telefono : ""; }

    public String getCargo() { return cargo != null ? cargo : ""; }
    public void setCargo(String cargo) { this.cargo = cargo != null ? cargo : ""; }

    public String getFotoPerfil() { return fotoPerfil != null ? fotoPerfil : ""; }
    public void setFotoPerfil(String fotoPerfil) { this.fotoPerfil = fotoPerfil != null ? fotoPerfil : ""; }

    public String getCodigoRecuperacion() { return codigoRecuperacion; }
    public void setCodigoRecuperacion(String codigoRecuperacion) { this.codigoRecuperacion = codigoRecuperacion; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
