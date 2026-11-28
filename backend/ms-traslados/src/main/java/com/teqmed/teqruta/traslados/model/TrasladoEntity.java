package com.teqmed.teqruta.traslados.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "traslados")
public class TrasladoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private Long clienteLocalId;

    @Column(nullable = false, length = 120)
    private String tecnico;

    @Column(nullable = false, length = 120)
    private String vehiculo;

    @Column(nullable = false, length = 40)
    private String tipoVehiculo;

    @Column(nullable = false, length = 160)
    private String destino;

    @Column(nullable = false, length = 100)
    private String ciudad;

    @Column(nullable = false, length = 10)
    private String horaInicio;

    @Column(nullable = false, length = 10)
    private String horaFin;

    @Column(nullable = false)
    private int kmOficiales;

    @Column(nullable = false)
    private int kmDeclarados;

    @Column(nullable = false)
    private int peaje;

    @Column(nullable = false)
    private int tarifaCombustible;

    @Column(nullable = false)
    private double rendimientoKmLitro;

    @Column(nullable = false)
    private int costoCombustible;

    @Column(nullable = false)
    private int costoTotal;

    @Column(nullable = false)
    private boolean tieneDesviacion;

    @Column(length = 160)
    private String ubicacionGps;

    @Column(length = 500)
    private String fotoUri;

    @Column(nullable = false, length = 30)
    private String estadoValidacion = "Pendiente";

    @Column(length = 300)
    private String observacionJefatura = "";

    @Column(nullable = false, length = 40)
    private String fechaRegistro = LocalDateTime.now().toString();

    public TrasladoEntity() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getClienteLocalId() { return clienteLocalId; }
    public void setClienteLocalId(Long clienteLocalId) { this.clienteLocalId = clienteLocalId; }

    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }

    public String getVehiculo() { return vehiculo; }
    public void setVehiculo(String vehiculo) { this.vehiculo = vehiculo; }

    public String getTipoVehiculo() { return tipoVehiculo; }
    public void setTipoVehiculo(String tipoVehiculo) { this.tipoVehiculo = tipoVehiculo; }

    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }

    public String getCiudad() { return ciudad; }
    public void setCiudad(String ciudad) { this.ciudad = ciudad; }

    public String getHoraInicio() { return horaInicio; }
    public void setHoraInicio(String horaInicio) { this.horaInicio = horaInicio; }

    public String getHoraFin() { return horaFin; }
    public void setHoraFin(String horaFin) { this.horaFin = horaFin; }

    public int getKmOficiales() { return kmOficiales; }
    public void setKmOficiales(int kmOficiales) { this.kmOficiales = kmOficiales; }

    public int getKmDeclarados() { return kmDeclarados; }
    public void setKmDeclarados(int kmDeclarados) { this.kmDeclarados = kmDeclarados; }

    public int getPeaje() { return peaje; }
    public void setPeaje(int peaje) { this.peaje = peaje; }

    public int getTarifaCombustible() { return tarifaCombustible; }
    public void setTarifaCombustible(int tarifaCombustible) { this.tarifaCombustible = tarifaCombustible; }

    public double getRendimientoKmLitro() { return rendimientoKmLitro; }
    public void setRendimientoKmLitro(double rendimientoKmLitro) { this.rendimientoKmLitro = rendimientoKmLitro; }

    public int getCostoCombustible() { return costoCombustible; }
    public void setCostoCombustible(int costoCombustible) { this.costoCombustible = costoCombustible; }

    public int getCostoTotal() { return costoTotal; }
    public void setCostoTotal(int costoTotal) { this.costoTotal = costoTotal; }

    public boolean isTieneDesviacion() { return tieneDesviacion; }
    public void setTieneDesviacion(boolean tieneDesviacion) { this.tieneDesviacion = tieneDesviacion; }

    public String getUbicacionGps() { return ubicacionGps; }
    public void setUbicacionGps(String ubicacionGps) { this.ubicacionGps = ubicacionGps; }

    public String getFotoUri() { return fotoUri; }
    public void setFotoUri(String fotoUri) { this.fotoUri = fotoUri; }

    public String getEstadoValidacion() { return estadoValidacion; }
    public void setEstadoValidacion(String estadoValidacion) { this.estadoValidacion = estadoValidacion; }

    public String getObservacionJefatura() { return observacionJefatura; }
    public void setObservacionJefatura(String observacionJefatura) { this.observacionJefatura = observacionJefatura; }

    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
