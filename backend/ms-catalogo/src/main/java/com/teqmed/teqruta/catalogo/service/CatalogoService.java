package com.teqmed.teqruta.catalogo.service;

import com.teqmed.teqruta.catalogo.dto.DestinoRequest;
import com.teqmed.teqruta.catalogo.dto.TarifaRequest;
import com.teqmed.teqruta.catalogo.model.DestinoEntity;
import com.teqmed.teqruta.catalogo.model.TarifaCombustibleEntity;
import com.teqmed.teqruta.catalogo.model.VehiculoEntity;
import com.teqmed.teqruta.catalogo.repository.DestinoRepository;
import com.teqmed.teqruta.catalogo.repository.TarifaRepository;
import com.teqmed.teqruta.catalogo.repository.VehiculoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CatalogoService {

    private final DestinoRepository destinoRepository;
    private final VehiculoRepository vehiculoRepository;
    private final TarifaRepository tarifaRepository;

    public CatalogoService(
            DestinoRepository destinoRepository,
            VehiculoRepository vehiculoRepository,
            TarifaRepository tarifaRepository
    ) {
        this.destinoRepository = destinoRepository;
        this.vehiculoRepository = vehiculoRepository;
        this.tarifaRepository = tarifaRepository;
    }

    public List<DestinoEntity> listarDestinos() {
        return destinoRepository.findAll();
    }

    public DestinoEntity crearDestino(DestinoRequest req) {
        double lat = req.latitud() != null ? req.latitud() : -36.8270;
        double lon = req.longitud() != null ? req.longitud() : -73.0503;
        DestinoEntity entity = new DestinoEntity(
                req.nombre().trim(),
                req.ciudad().trim(),
                req.distanciaOficialKm(),
                req.peajeReferencial(),
                lat,
                lon
        );
        return destinoRepository.save(entity);
    }

    public void eliminarDestino(Long id) {
        if (destinoRepository.count() <= 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Debe mantenerse al menos 1 destino en el catastro");
        }
        if (!destinoRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Destino no encontrado");
        }
        destinoRepository.deleteById(id);
    }

    public List<VehiculoEntity> listarVehiculos() {
        return vehiculoRepository.findAll();
    }

    public TarifaCombustibleEntity obtenerTarifa() {
        return tarifaRepository.findById(1L)
                .orElseGet(() -> tarifaRepository.save(new TarifaCombustibleEntity(1L, 1320, "Tarifa Base TEQMED")));
    }

    public TarifaCombustibleEntity actualizarTarifa(TarifaRequest req) {
        TarifaCombustibleEntity tarifa = obtenerTarifa();
        tarifa.setPrecioLitro(req.precioLitro());
        tarifa.setFuente(req.fuente() != null && !req.fuente().isBlank() ? req.fuente().trim() : "Ajuste Administrador");
        tarifa.setActualizadoEn(LocalDateTime.now().toString());
        return tarifaRepository.save(tarifa);
    }
}
