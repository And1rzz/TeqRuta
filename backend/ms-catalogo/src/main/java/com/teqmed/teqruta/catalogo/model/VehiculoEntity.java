package com.teqmed.teqruta.catalogo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "vehiculos")
public class VehiculoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nombre;

    @Column(nullable = false, length = 40)
    private String tipo; // Empresa o Particular

    @Column(nullable = false)
    private double rendimientoKmLitro;

    public VehiculoEntity() {}

    public VehiculoEntity(String nombre, String tipo, double rendimientoKmLitro) {
        this.nombre = nombre;
        this.tipo = tipo;
        this.rendimientoKmLitro = rendimientoKmLitro;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public double getRendimientoKmLitro() { return rendimientoKmLitro; }
    public void setRendimientoKmLitro(double rendimientoKmLitro) { this.rendimientoKmLitro = rendimientoKmLitro; }
}
