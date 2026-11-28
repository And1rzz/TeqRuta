package com.teqmed.teqruta.catalogo.controller;

import com.teqmed.teqruta.catalogo.dto.DestinoRequest;
import com.teqmed.teqruta.catalogo.dto.TarifaRequest;
import com.teqmed.teqruta.catalogo.model.DestinoEntity;
import com.teqmed.teqruta.catalogo.model.TarifaCombustibleEntity;
import com.teqmed.teqruta.catalogo.model.VehiculoEntity;
import com.teqmed.teqruta.catalogo.service.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@Tag(name = "Catálogo y Tarifas", description = "Clínicas, hospitales, flota vehicular y tarifa centralizada")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping("/health")
    @Operation(summary = "Estado del microservicio ms-catalogo")
    public Map<String, String> health() {
        return Map.of("service", "ms-catalogo", "status", "UP");
    }

    @GetMapping("/destinos")
    @Operation(summary = "Listar clínicas y hospitales del catastro")
    public List<DestinoEntity> listarDestinos() {
        return catalogoService.listarDestinos();
    }

    @PostMapping("/destinos")
    @Operation(summary = "Registrar nuevo cliente/centro médico")
    public ResponseEntity<DestinoEntity> crearDestino(@Valid @RequestBody DestinoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(catalogoService.crearDestino(request));
    }

    @DeleteMapping("/destinos/{id}")
    @Operation(summary = "Eliminar destino del catastro")
    public ResponseEntity<Void> eliminarDestino(@PathVariable Long id) {
        catalogoService.eliminarDestino(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/vehiculos")
    @Operation(summary = "Listar flota de vehículos")
    public List<VehiculoEntity> listarVehiculos() {
        return catalogoService.listarVehiculos();
    }

    @GetMapping("/tarifa")
    @Operation(summary = "Obtener tarifa centralizada vigente por litro")
    public TarifaCombustibleEntity obtenerTarifa() {
        return catalogoService.obtenerTarifa();
    }

    @PutMapping("/tarifa")
    @Operation(summary = "Actualizar tarifa centralizada de combustible")
    public TarifaCombustibleEntity actualizarTarifa(@Valid @RequestBody TarifaRequest request) {
        return catalogoService.actualizarTarifa(request);
    }
}
