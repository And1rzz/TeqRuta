package com.teqmed.teqruta.catalogo.model;

import jakarta.persistence.*;

@Entity
@Table(name = "destinos")
public class DestinoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 160)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String ciudad;

    @Column(nullable = false)
    private int distanciaOficialKm;

    @Column(nullable = false)
    private int peajeReferencial;

    @Column(nullable = false)
    private double latitud = -36.8270;

    @Column(nullable = false)
    private double longitud = -73.0503;

    public DestinoEntity() {}

    public DestinoEntity(String nombre, String ciudad, int distanciaOficialKm, int peajeReferencial, double latitud, double longitud) {
        this.nombre = nombre;
        this.ciudad = ciudad;
        this.distanciaOficialKm = distanciaOficialKm;
        this.peajeReferencial = peajeReferencial;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public int getDistanciaOficialKm() { return distanciaOficialKm; }
    public void setDistanciaOficialKm(int distanciaOficialKm) { this.distanciaOficialKm = distanciaOficialKm; }

    public int getPeajeReferencial() { return peajeReferencial; }
    public void setPeajeReferencial(int peajeReferencial) { this.peajeReferencial = peajeReferencial; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }
}
