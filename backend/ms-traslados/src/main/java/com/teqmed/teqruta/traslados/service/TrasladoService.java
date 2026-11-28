package com.teqmed.teqruta.traslados.service;

import com.teqmed.teqruta.traslados.dto.ResumenCostosResponse;
import com.teqmed.teqruta.traslados.dto.TrasladoRequest;
import com.teqmed.teqruta.traslados.dto.ValidacionRequest;
import com.teqmed.teqruta.traslados.model.TrasladoEntity;
import com.teqmed.teqruta.traslados.repository.TrasladoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TrasladoService {

    private static final Set<String> ESTADOS_VALIDOS = Set.of("Pendiente", "Validado", "Observado");

    private final TrasladoRepository repository;

    public TrasladoService(TrasladoRepository repository) {
        this.repository = repository;
    }

    public List<TrasladoEntity> listarTodos() {
        return repository.findAllByOrderByIdDesc();
    }

    public TrasladoEntity obtenerPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Traslado no encontrado: " + id));
    }

    public TrasladoEntity registrar(TrasladoRequest req) {
        // Idempotencia por clienteLocalId para sincronización offline segura
        if (req.clienteLocalId() != null) {
            Optional<TrasladoEntity> yaExistente = repository.findByClienteLocalId(req.clienteLocalId());
            if (yaExistente.isPresent()) {
                return yaExistente.get();
            }
        }

        double rendimiento = (req.rendimientoKmLitro() != null && req.rendimientoKmLitro() > 0)
                ? req.rendimientoKmLitro()
                : 14.5;

        int costoCombustible = calcularCostoCombustible(req.kmDeclarados(), rendimiento, req.tarifaCombustible());
        int costoTotal = costoCombustible + req.peaje();
        boolean desviacion = detectarDesviacion(req.kmDeclarados(), req.kmOficiales());

        TrasladoEntity entity = new TrasladoEntity();
        entity.setClienteLocalId(req.clienteLocalId());
        entity.setTecnico(req.tecnico().trim());
        entity.setVehiculo(req.vehiculo().trim());
        entity.setTipoVehiculo(req.tipoVehiculo().trim());
        entity.setDestino(req.destino().trim());
        entity.setCiudad(req.ciudad().trim());
        entity.setHoraInicio(req.horaInicio().trim());
        entity.setHoraFin(req.horaFin().trim());
        entity.setKmOficiales(req.kmOficiales());
        entity.setKmDeclarados(req.kmDeclarados());
        entity.setPeaje(req.peaje());
        entity.setTarifaCombustible(req.tarifaCombustible());
        entity.setRendimientoKmLitro(rendimiento);
        entity.setCostoCombustible(costoCombustible);
        entity.setCostoTotal(costoTotal);
        entity.setTieneDesviacion(desviacion);
        entity.setUbicacionGps(req.ubicacionGps() != null ? req.ubicacionGps() : "Sin ubicación capturada");
        entity.setFotoUri(req.fotoUri() != null ? req.fotoUri() : "");
        entity.setEstadoValidacion(
                req.estadoValidacion() != null && ESTADOS_VALIDOS.contains(req.estadoValidacion())
                        ? req.estadoValidacion()
                        : "Pendiente"
        );
        entity.setObservacionJefatura(req.observacionJefatura() != null ? req.observacionJefatura() : "");
        entity.setFechaRegistro(LocalDateTime.now().toString());

        return repository.save(entity);
    }

    public List<TrasladoEntity> sincronizarLote(List<TrasladoRequest> lote) {
        List<TrasladoEntity> resultados = new ArrayList<>();
        for (TrasladoRequest req : lote) {
            resultados.add(registrar(req));
        }
        return resultados;
    }

    public TrasladoEntity actualizarValidacion(Long id, ValidacionRequest request) {
        if (!ESTADOS_VALIDOS.contains(request.estadoValidacion())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Estado inválido. Permitidos: Pendiente, Validado, Observado"
            );
        }
        TrasladoEntity traslado = obtenerPorId(id);
        traslado.setEstadoValidacion(request.estadoValidacion());
        if (request.observacionJefatura() != null) {
            traslado.setObservacionJefatura(request.observacionJefatura().trim());
        }
        return repository.save(traslado);
    }

    public void eliminar(Long id) {
        if (!repository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Traslado no encontrado");
        }
        repository.deleteById(id);
    }

    public ResumenCostosResponse generarResumen() {
        List<TrasladoEntity> todos = repository.findAll();
        int kmTotales = todos.stream().mapToInt(TrasladoEntity::getKmDeclarados).sum();
        int gastoTotal = todos.stream().mapToInt(TrasladoEntity::getCostoTotal).sum();
        int totalDesviaciones = (int) todos.stream().filter(TrasladoEntity::isTieneDesviacion).count();
        int pendientes = (int) todos.stream().filter(t -> "Pendiente".equalsIgnoreCase(t.getEstadoValidacion())).count();

        return new ResumenCostosResponse(
                todos.size(),
                kmTotales,
                gastoTotal,
                totalDesviaciones,
                pendientes,
                agrupar(todos, t -> t.getDestino() + " (" + t.getCiudad() + ")"),
                agrupar(todos, TrasladoEntity::getTecnico),
                agrupar(todos, t -> t.getVehiculo() + " · " + t.getTipoVehiculo())
        );
    }

    private List<ResumenCostosResponse.ItemAgrupado> agrupar(
            List<TrasladoEntity> lista,
            java.util.function.Function<TrasladoEntity, String> extractor
    ) {
        return lista.stream()
                .collect(Collectors.groupingBy(extractor))
                .entrySet().stream()
                .map(entry -> new ResumenCostosResponse.ItemAgrupado(
                        entry.getKey(),
                        entry.getValue().size(),
                        entry.getValue().stream().mapToInt(TrasladoEntity::getKmDeclarados).sum(),
                        entry.getValue().stream().mapToInt(TrasladoEntity::getCostoTotal).sum()
                ))
                .sorted(Comparator.comparingInt(ResumenCostosResponse.ItemAgrupado::costoTotal).reversed())
                .toList();
    }

    public static int calcularCostoCombustible(int kmDeclarados, double rendimientoKmLitro, int tarifaPorLitro) {
        if (kmDeclarados <= 0 || rendimientoKmLitro <= 0.0) return 0;
        return (int) Math.round((kmDeclarados / rendimientoKmLitro) * tarifaPorLitro);
    }

    public static boolean detectarDesviacion(int kmDeclarados, int kmOficiales) {
        if (kmOficiales <= 0) return false;
        long maximoPermitido = Math.round(kmOficiales * 1.20);
        return kmDeclarados > maximoPermitido;
    }
}
