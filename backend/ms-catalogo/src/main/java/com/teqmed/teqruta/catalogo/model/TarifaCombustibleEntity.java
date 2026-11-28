package com.teqmed.teqruta.catalogo.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tarifa_combustible")
public class TarifaCombustibleEntity {

    @Id
    private Long id = 1L;

    @Column(nullable = false)
    private int precioLitro;

    @Column(nullable = false, length = 120)
    private String fuente;

    @Column(nullable = false, length = 40)
    private String actualizadoEn;

    public TarifaCombustibleEntity() {}

    public TarifaCombustibleEntity(Long id, int precioLitro, String fuente) {
        this.id = id;
        this.precioLitro = precioLitro;
        this.fuente = fuente;
        this.actualizadoEn = LocalDateTime.now().toString();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public int getPrecioLitro() { return precioLitro; }
    public void setPrecioLitro(int precioLitro) { this.precioLitro = precioLitro; }

    public String getFuente() { return fuente; }
    public void setFuente(String fuente) { this.fuente = fuente; }

    public String getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(String actualizadoEn) { this.actualizadoEn = actualizadoEn; }
}
