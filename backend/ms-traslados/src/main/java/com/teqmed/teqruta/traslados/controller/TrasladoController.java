package com.teqmed.teqruta.traslados.controller;

import com.teqmed.teqruta.traslados.dto.ResumenCostosResponse;
import com.teqmed.teqruta.traslados.dto.TrasladoRequest;
import com.teqmed.teqruta.traslados.dto.ValidacionRequest;
import com.teqmed.teqruta.traslados.model.TrasladoEntity;
import com.teqmed.teqruta.traslados.service.TrasladoService;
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
@Tag(name = "Traslados y Costos", description = "Registro en terreno, sincronización offline, auditoría y reportes")
public class TrasladoController {

    private final TrasladoService trasladoService;

    public TrasladoController(TrasladoService trasladoService) {
        this.trasladoService = trasladoService;
    }

    @GetMapping("/health")
    @Operation(summary = "Estado del microservicio ms-traslados")
    public Map<String, String> health() {
        return Map.of("service", "ms-traslados", "status", "UP");
    }

    @GetMapping("/traslados")
    @Operation(summary = "Listar todos los traslados registrados")
    public List<TrasladoEntity> listar() {
        return trasladoService.listarTodos();
    }

    @GetMapping("/traslados/{id}")
    @Operation(summary = "Obtener detalle de un traslado por ID")
    public TrasladoEntity obtener(@PathVariable Long id) {
        return trasladoService.obtenerPorId(id);
    }

    @PostMapping("/traslados")
    @Operation(summary = "Registrar nuevo traslado con cálculo centralizado de costos")
    public ResponseEntity<TrasladoEntity> registrar(@Valid @RequestBody TrasladoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trasladoService.registrar(request));
    }

    @PostMapping("/traslados/sync")
    @Operation(summary = "Sincronización en lote de traslados capturados sin conexión")
    public ResponseEntity<List<TrasladoEntity>> sincronizarLote(@Valid @RequestBody List<TrasladoRequest> lote) {
        return ResponseEntity.ok(trasladoService.sincronizarLote(lote));
    }

    @PatchMapping("/traslados/{id}/validacion")
    @Operation(summary = "Validar u observar traslado por Jefatura de Servicio Técnico")
    public TrasladoEntity validar(@PathVariable Long id, @Valid @RequestBody ValidacionRequest request) {
        return trasladoService.actualizarValidacion(id, request);
    }

    @DeleteMapping("/traslados/{id}")
    @Operation(summary = "Eliminar traslado")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        trasladoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/traslados/resumen")
    @Operation(summary = "Obtener consolidado financiero de costos por cliente, técnico y vehículo")
    public ResumenCostosResponse resumen() {
        return trasladoService.generarResumen();
    }
}
